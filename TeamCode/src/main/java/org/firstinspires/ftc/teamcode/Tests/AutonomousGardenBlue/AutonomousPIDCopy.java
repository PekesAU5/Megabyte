
package org.firstinspires.ftc.teamcode.Tests.AutonomousGardenBlue;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Ground.IntakeConstants;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.Subsystems.Robot;

@Autonomous(name = "AutonomousPIDCopy", group = "LinearOpMode")
public class AutonomousPIDCopy extends LinearOpMode {

    private DcMotor frontLeftDrive, backLeftDrive, frontRightDrive, backRightDrive;
    private IMU imu;
    private Robot robot = null;
    private final ElapsedTime runtime = new ElapsedTime();

    // ---------- Encoder constants ----------
    static final double COUNTS_PER_MOTOR_REV = 537.7;   // goBILDA 5203, 19.2:1
    static final double DRIVE_GEAR_REDUCTION = 1.0;
    static final double WHEEL_DIAMETER_CM = 9.6;
    static final double TICKS_PER_CM =
            (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (Math.PI * WHEEL_DIAMETER_CM);

    // Mecanum wheels travel more ticks per cm when strafing. TUNE THIS (see instructions).
    static final double STRAFE_MULTIPLIER = 1.1;

    static final double DRIVE_SPEED = 0.4;
    static final double STRAFE_SPEED = 0.4;
    static final double MIN_SPEED = 0.15;     // below this the robot may not move
    static final double POSITION_TOLERANCE_CM = 1.0;

    // ---------- PID gains (starting values, TUNE THEM) ----------
    static final double HEADING_KP = 0.02;    // turn power per degree of error
    static final double HEADING_KI = 0.0;
    static final double HEADING_KD = 0.002;
    static final double DISTANCE_KP = 0.02;   // speed per cm remaining (slows down near target)

    // If the robot "corrects" the wrong way (spins away from the target heading), change to -1.
    static final double HEADING_SIGN =   -1.0;

    private final PIDController headingPid =
            new PIDController(HEADING_KP, HEADING_KI, HEADING_KD, 0.5);

    private double targetHeading = 0; // degrees, 0 = direction the robot faced at init

    @Override
    public void runOpMode() {
        robot = new Robot(hardwareMap);

        frontRightDrive = hardwareMap.get(DcMotor.class, "fr");
        backRightDrive = hardwareMap.get(DcMotor.class, "br");
        frontLeftDrive = hardwareMap.get(DcMotor.class, "fl");
        backLeftDrive = hardwareMap.get(DcMotor.class, "bl");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // BRAKE: motors resist rolling when power is 0, so the robot stops where you expect.
        for (DcMotor m : new DcMotor[]{frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        // IMU: set these two directions to match how the Control Hub is MOUNTED on your robot.
        imu = hardwareMap.get(IMU.class, "imu");
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD)));
        imu.resetYaw();

        setDriveMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", "Initialized");
        telemetry.update();
        waitForStart();

        // Distances in cm. forward: + = forward. strafe: + = right, - = left.
        StopTransfer();
        ActivateShoot();
        ActivateTransfer();
        sleep(5000);
        StopShooter();

        move(50.95, 0, DRIVE_SPEED, 3);          // S1: forward
        move(0, -133, STRAFE_SPEED, 4);          // S2: strafe left
        ActivateIntake();
        sleep(2000);
        move(-45.95, 0, DRIVE_SPEED, 2);         // S3: reverse
        StopTransfer();
        move(10, 0, DRIVE_SPEED, 2);             // forward
        move(0, 63, STRAFE_SPEED, 3);            // strafe right
        move(243.8, 0, DRIVE_SPEED, 4);          // forward (park)
        move(0, -63, STRAFE_SPEED, 2);           // strafe left

        telemetry.addData("Path", "Complete");
        telemetry.update();
        sleep(1000);
    }

    // ------------------------------------------------------------------
    // Drive a straight line (forward and/or strafe) while the IMU holds the heading.
    // ------------------------------------------------------------------
    public void move(double forwardCm, double strafeCm, double maxSpeed, double timeoutS) {
        if (!opModeIsActive()) return;

        setDriveMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMode(DcMotor.RunMode.RUN_USING_ENCODER);
        headingPid.reset();
        runtime.reset();

        while (opModeIsActive() && runtime.seconds() < timeoutS) {
            int fl = frontLeftDrive.getCurrentPosition();
            int fr = frontRightDrive.getCurrentPosition();
            int bl = backLeftDrive.getCurrentPosition();
            int br = backRightDrive.getCurrentPosition();

            // Convert wheel ticks into how far the robot actually moved.
            double doneForward = (fl + fr + bl + br) / 4.0 / TICKS_PER_CM;
            double doneStrafe = (fl - fr - bl + br) / 4.0 / TICKS_PER_CM / STRAFE_MULTIPLIER;

            double errForward = forwardCm - doneForward;
            double errStrafe = strafeCm - doneStrafe;
            double remaining = Math.hypot(errForward, errStrafe);

            if (remaining < POSITION_TOLERANCE_CM) break;

            // Speed: proportional to distance left, so it slows down smoothly at the end.
            double speed = Math.max(MIN_SPEED, Math.min(maxSpeed, remaining * DISTANCE_KP));
            double forward = speed * errForward / remaining;
            double strafe = speed * errStrafe / remaining;

            // Heading PID: this is what keeps the robot from rotating/drifting sideways.
            double turn = headingCorrection();

            setMecanumPower(forward, strafe, turn);

            telemetry.addData("Forward", "%.1f / %.1f cm", doneForward, forwardCm);
            telemetry.addData("Strafe", "%.1f / %.1f cm", doneStrafe, strafeCm);
            telemetry.addData("Heading", "%.1f (target %.1f)", getHeading(), targetHeading);
            telemetry.update();
        }

        setMecanumPower(0, 0, 0);
        sleep(250);
    }

    /** Rotate in place to an absolute heading (degrees, + = counterclockwise). */
    public void turnToHeading(double headingDeg, double timeoutS) {
        if (!opModeIsActive()) return;
        targetHeading = headingDeg;
        headingPid.reset();
        runtime.reset();

        while (opModeIsActive() && runtime.seconds() < timeoutS) {
            double error = PIDController.angleWrap(targetHeading - getHeading());
            if (Math.abs(error) < 1.0) break;
            setMecanumPower(0, 0, headingCorrection());
        }
        setMecanumPower(0, 0, 0);
        sleep(250);
    }

    // ---------- helpers ----------
    private double getHeading() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }

    private double headingCorrection() {
        double error = PIDController.angleWrap(targetHeading - getHeading());
        // IMU yaw is counterclockwise-positive; positive "turn" in the mecanum math is clockwise.
        double out = -headingPid.calculate(error) * HEADING_SIGN;
        return Math.max(-0.4, Math.min(0.4, out));
    }

    private void setMecanumPower(double forward, double strafe, double turn) {
        double fl = forward + strafe + turn;
        double fr = forward - strafe - turn;
        double bl = forward - strafe + turn;
        double br = forward + strafe - turn;

        double max = Math.max(1.0, Math.max(Math.abs(fl),
                Math.max(Math.abs(fr), Math.max(Math.abs(bl), Math.abs(br)))));

        frontLeftDrive.setPower(fl / max);
        frontRightDrive.setPower(fr / max);
        backLeftDrive.setPower(bl / max);
        backRightDrive.setPower(br / max);
    }

    private void setDriveMode(DcMotor.RunMode mode) {
        frontLeftDrive.setMode(mode);
        frontRightDrive.setMode(mode);
        backLeftDrive.setMode(mode);
        backRightDrive.setMode(mode);
    }

    public void ActivateShoot() { robot.shooter.setShooterPower(1.0); }

    public void ActivateTransfer() {
        robot.transfer.OPEN();
        robot.transfer.activateShootTransfer();
    }

    public void ActivateIntake() {
        robot.intake.UP();
        robot.intake.in(IntakeConstants.INTAKE_MOTOR_POWER);
    }

    public void StopTransfer() { robot.transfer.stopTransfer(); }
    public void StopShooter()  { robot.shooter.stop(); }
    public void StopIntake()   { robot.intake.stop(); }
}
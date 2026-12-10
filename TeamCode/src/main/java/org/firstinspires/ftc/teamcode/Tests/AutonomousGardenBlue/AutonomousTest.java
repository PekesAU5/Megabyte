package org.firstinspires.ftc.teamcode.Tests.AutonomousGardenBlue;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Ground.IntakeConstants;
import org.firstinspires.ftc.teamcode.Ground.ShooterConstants;
import org.firstinspires.ftc.teamcode.Subsystems.Robot;

@Autonomous (name ="AutonomousGardenBlue", group = "LinearOpMode")
public class AutonomousTest extends LinearOpMode {

    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;

    /*private DcMotor intakeMotor = null;

    private Servo leftServo = null;
    private  Servo rightServo = null;

    private DcMotor leftShootMotor = null;
    private DcMotor rightShootMotor = null;

     */
    private ElapsedTime runtime = new ElapsedTime();
    private Robot robot = null; // Keep null here!

    static final double COUNTS_PER_MOTOR_REV = 537.7;   // goBILDA 5203, 19.2:1 (includes the gearbox)
    static final double DRIVE_GEAR_REDUCTION = 1.0;     // only change if you add gears/belts after the motor
    static final double WHEEL_DIAMETER_CM = 9.6;        // 96 mm wheel
    static final double TICKS_PER_CM =
            (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (Math.PI * WHEEL_DIAMETER_CM);
    static final double DRIVE_SPEED = 0.4;
    static final double TURN_SPEED = 0.5;
    static final double STRAFE_SPEED= 0.4;

    @Override
    public void runOpMode(){
        robot = new Robot(hardwareMap); // Initialize here while hardwareMap is valid

        frontRightDrive = hardwareMap.get(DcMotor.class, "fr");
        backRightDrive = hardwareMap.get(DcMotor.class, "br");
        frontLeftDrive = hardwareMap.get(DcMotor.class, "fl");
        backLeftDrive = hardwareMap.get(DcMotor.class, "bl");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        /*intakeMotor = hardwareMap.get(DcMotor.class, "intake");

        leftServo = hardwareMap.get(Servo.class, "lservo");
        rightServo = hardwareMap.get(Servo.class, "rservo");

        leftShootMotor = hardwareMap.get(DcMotor.class, "lshoot");
        rightShootMotor = hardwareMap.get(DcMotor.class, "rshoot");

         */

        //RESETTING ENCODERS BEFORE THE PROGRAM BEGINS
        frontLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        telemetry.addData("Starting at",  "%7d :%7d",
                frontLeftDrive.getCurrentPosition(),
                frontRightDrive.getCurrentPosition(),
                backLeftDrive.getCurrentPosition(),
                backRightDrive.getCurrentPosition());

        telemetry.update();
        // Wait for the game to start (driver presses START)
        waitForStart();
        // Step through each leg of the path,
        // Note: Reverse movement is obtained by setting a negative distance (not speed)
        // TILES: 24 in. by 24 in. by 0.59 in. (60.95 cm by 60.95 cm by 1.50 cm)
        // FIElD: 144 in. by 144 in. (365.75 cm by 365.75 cm)
        // ALLIANCE AREA: 97 in. (246.40 cm) wide by 54 in. (137.15 cm)
        // LOADING ZONE: 23 in. (58.40 cm) wide by 11 in. (27.95 cm)
        // GARDEN: 23 in. (58.40 cm) by 2 in. (5.10 cm) wide
        // ROBOT SIZES: 44 cm wide by 50 cm
        StopTransfer();

        ActivateShoot();

        ActivateTransfer();

        sleep(5000);

        StopShooter();

        encoderDrive(DRIVE_SPEED,50.95,  50.95, 50.95, 50.95,3);  // S1: Forward 50.95 cm with 3 Sec timeout
        encoderDrive(STRAFE_SPEED,   -130.375,  130.375, 130.375,-130.375,3);  // S2: strafe left, 3 sec timeout

        ActivateIntake();
        sleep(2000);
        encoderDrive(DRIVE_SPEED, -45.95, -45.95, -45.95,-45.95,2);  // S3: Reverse 45.95 cm with 2 Sec timeout
        //cambiar los timeoutS
        //modificar STRAFE

        StopTransfer();

        encoderDrive(DRIVE_SPEED,10,  10, 10, 10,2);  // S1: Forward 10 cm with 2 Sec timeout
        encoderDrive(STRAFE_SPEED,  65.95, -60.95, -60.95,65.95,3);  // S2: Turn Right 12 cm with 4 Sec timeout
        encoderDrive(DRIVE_SPEED,243.8,243.8,243.8,243.8,4);
        encoderDrive(STRAFE_SPEED, -70.95,70.95,70.95,- 70.95,1);

        sleep(6000);
        telemetry.addData("Path", "Complete");
        telemetry.update();
        sleep(1000);  // pause to display final telemetry message.

    }

    /*
*  Method to perform a relative move, based on encoder counts.                                                                                                                                                              `
     *  Encoders are not reset as the move is based on the current position.
     *  Move will stop if any of three conditions occur:
     *  1) Move gets to the desired position
     *  2) Move runs out of time
     *  3) Driver stops the OpMode running.
     */
    public void encoderDrive(double speed,
                             double frontLeftCM, double frontRightCM,
                             double backLeftCM, double backRightCM,
                             double timeoutS) {
        int newFrontLeftTarget;
        int newFrontRightTarget;
        int newBackRightTarget;
        int newBackLeftTarget;

        // Ensure that the OpMode is still active
        if (opModeIsActive()) {

            // Determine new target position, and pass to motor controller
            newFrontLeftTarget = frontLeftDrive.getCurrentPosition() + (int)(frontLeftCM * TICKS_PER_CM);
            newFrontRightTarget = frontRightDrive.getCurrentPosition() + (int)(frontRightCM * TICKS_PER_CM);
            newBackRightTarget = backRightDrive.getCurrentPosition() + (int)(backRightCM * TICKS_PER_CM);
            newBackLeftTarget = backLeftDrive.getCurrentPosition() + (int)(backLeftCM * TICKS_PER_CM);

            frontLeftDrive.setTargetPosition(newFrontLeftTarget);
            frontRightDrive.setTargetPosition(newFrontRightTarget);
            backLeftDrive.setTargetPosition(newBackLeftTarget);
            backRightDrive.setTargetPosition(newBackRightTarget);

            // Turn On RUN_TO_POSITION
            frontLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            frontRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backLeftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backRightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);


            // reset the timeout time and start motion.
            runtime.reset();
            frontLeftDrive.setPower(Math.abs(speed));
            frontRightDrive.setPower(Math.abs(speed));
            backLeftDrive.setPower(Math.abs(speed));
            backRightDrive.setPower(Math.abs(speed));

            // keep looping while we are still active, and there is time left, and both motors are running.
            // Note: We use (isBusy() && isBusy()) in the loop test, which means that when EITHER motor hits
            // its target position, the motion will stop.  This is "safer" in the event that the robot will
            // always end the motion as soon as possible.
            // However, if you require that BOTH motors have finished their moves before the robot continues
            // onto the next step, use (isBusy() || isBusy()) in the loop test.
            while (opModeIsActive() &&
                    (runtime.seconds() < timeoutS) &&
                    (frontLeftDrive.isBusy() && frontRightDrive.isBusy()
                            && backRightDrive.isBusy() && backLeftDrive.isBusy())) {

                // Display it for the driver.
                telemetry.addData("Running to", "%7d :%7d :%7d :%7d",
                        newFrontLeftTarget, newFrontRightTarget, newBackLeftTarget, newBackRightTarget);
                telemetry.addData("Currently at", "%7d :%7d :%7d :%7d",
                        frontLeftDrive.getCurrentPosition(), frontRightDrive.getCurrentPosition(),
                        backLeftDrive.getCurrentPosition(), backRightDrive.getCurrentPosition());
                telemetry.update();
            }

            // Stop all motion;
            frontLeftDrive.setPower(0);
            frontRightDrive.setPower(0);
            backLeftDrive.setPower(0);
            backRightDrive.setPower(0);

            // Turn off RUN_TO_POSITION
            frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            sleep(250);   // optional pause after each move.
        }
    }
    public void ActivateShoot(){

        robot.shooter.setShooterPower(1.0);
    }
    public void ActivateTransfer(){

        robot.transfer.OPEN();
        robot.transfer.activateShootTransfer();
    }

    public void ActivateIntake(){

        robot.intake.UP();
        robot.intake.in(IntakeConstants.INTAKE_MOTOR_POWER);
    }
    public void StopTransfer(){
        robot.transfer.stopTransfer();
    }
    public void StopShooter(){
        robot.shooter.stop();
    }

    public void StopIntake(){
        robot.intake.stop();
    }



    }

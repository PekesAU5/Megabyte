package org.firstinspires.ftc.teamcode.mechanisms;


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Ground.IntakeConstants;
import org.firstinspires.ftc.teamcode.Ground.ShooterConstants;
import org.firstinspires.ftc.teamcode.Subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.LimelightAlignSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.Robot;

@TeleOp (name = "MegabyteCodeTest", group = "Test")
public class MegabyteCodeTest extends LinearOpMode {

    private final double TRIGGER_THRESHOLD = 0.2;

    private boolean wasAligning = false;
    private boolean wasAligned = false;

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap);
        LimelightAlignSubsystem limelight = new LimelightAlignSubsystem(hardwareMap, robot.drive);

        robot.intake.resetservo();

        boolean manualAlliance = false;
        while (opModeInInit()) {
            limelight.update();

            if (gamepad1.x) { limelight.setBlueAlliance(true);  manualAlliance = true; }
            if (gamepad1.b) { limelight.setBlueAlliance(false); manualAlliance = true; }
            if (!manualAlliance) limelight.detectAlliance();

            telemetry.addLine("X = azul | B = rojo");
            limelight.addTelemetry(telemetry);
            telemetry.update();
        }

        while (opModeIsActive()) {
            limelight.update();

            driveOrAlign(robot, limelight);

            shooter(robot);
            intakeAndTransfer(gamepad1.right_trigger > TRIGGER_THRESHOLD, robot);
            flowerIntake(robot);
            zeroServos(robot);

            telemetry.addData("Shooter RPM", "%.0f / %.0f", robot.shooter.getRPM(), robot.shooter.getTargetRPM());
            telemetry.addData("Ready to shoot", robot.shooter.inToleranceRPM());
            telemetry.addData("Transfer servo pos", "%.2f", robot.transfer.getServoPosition());
            limelight.addTelemetry(telemetry);
            telemetry.update();
        }
        robot.stopAll();
        limelight.stopLimelight();
    }

    private void driveOrAlign(Robot robot, LimelightAlignSubsystem limelight) {
        double forward = gamepad1.left_stick_y;
        double strafe = -gamepad1.left_stick_x * DriveSubsystem.STRAFE;
        double turn = -gamepad1.right_stick_x;

        boolean aligning = gamepad1.right_bumper;

        if (aligning && !wasAligning) {
            limelight.resetPid();
        }

        if (aligning) {
            limelight.align(forward, strafe, turn);

            boolean aligned = limelight.isAligned();
            if (aligned && !wasAligned) {
                gamepad1.rumble(200);
            }
            wasAligned = aligned;
        } else {
            robot.drive.drive(forward, strafe, turn);
            wasAligned = false;
        }

        wasAligning = aligning;
    }

    private void shooter(Robot robot) {
        double power = gamepad1.right_trigger > TRIGGER_THRESHOLD ? ShooterConstants.SHOOTER_POWER : 0;
        robot.shooter.setShooterPower(power);
    }

    private void intakeAndTransfer(boolean shooterOn, Robot robot) {
        boolean reverse = gamepad1.left_bumper;
        boolean intake = gamepad1.left_trigger > TRIGGER_THRESHOLD;
        boolean readyToShoot = shooterOn && robot.shooter.inToleranceRPM();

        // Intake
        robot.intake.setPower(reverse ? IntakeConstants.INTAKE_REVERSE_POWER : intake ? IntakeConstants.INTAKE_MOTOR_POWER : 0);
        if (readyToShoot) {
            robot.transfer.OPEN();
            robot.transfer.activateShootTransfer();
        } else if (reverse) {
            robot.transfer.reverseTransfer();
        } else if (intake) {
            robot.transfer.activateIntakeTransfer();
        } else {
            robot.transfer.CLOSE();
            robot.transfer.stopTransfer();
        }
    }

    private void flowerIntake(Robot robot){
        boolean up = gamepad1.y;
        boolean down = gamepad1.a;
        if(up){
            robot.intake.UP();
        }
        if(down) {
            robot.intake.DOWN();
        }
    }

    private void zeroServos(Robot robot){
        boolean reset = gamepad1.start;
        if(reset){
            robot.intake.resetservo();
            robot.transfer.resetServo();
        }
    }
}

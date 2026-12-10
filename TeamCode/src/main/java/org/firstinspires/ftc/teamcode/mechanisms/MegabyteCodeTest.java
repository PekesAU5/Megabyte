package org.firstinspires.ftc.teamcode.mechanisms;


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Ground.IntakeConstants;
import org.firstinspires.ftc.teamcode.Ground.ShooterConstants;
import org.firstinspires.ftc.teamcode.Subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.Robot;

@TeleOp (name = "MegabyteCodeTest", group = "Test")
public class MegabyteCodeTest extends LinearOpMode {


    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap);
        telemetry.addData("Status", "Robot Initialized");
        telemetry.update();

        robot.transfer.resetServo();
        robot.intake.resetservo();

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("Shooter RPM", robot.shooter.getRPM());
            telemetry.update();
            robot.drive.drive(gamepad1.left_stick_y, -gamepad1.left_stick_x * DriveSubsystem.STRAFE, -gamepad1.right_stick_x);

            if (gamepad1.left_bumper) {
                robot.intake.setPower(IntakeConstants.INTAKE_REVERSE_POWER);
                robot.transfer.reverseTransfer();


            }

            if (gamepad1.left_trigger > 0.2) {
                robot.intake.setPower(IntakeConstants.INTAKE_MOTOR_POWER);
                robot.transfer.activateIntakeTransfer();
            }


            if (gamepad1.right_trigger > 0.3) {
                robot.shooter.setShooterPower(ShooterConstants.SHOOTER_POWER);

            } else {
                robot.shooter.stop();
            }

            if (robot.shooter.getRPM() > 2600) {
                robot.transfer.activateShootTransfer();
                robot.transfer.OPEN();
            }


            robot.intake.stop();
            robot.transfer.stopTransfer();


            if (gamepad1.x) {
                robot.transfer.CLOSE();
            } else if (gamepad1.b) {
                robot.transfer.OPEN();
            }

            if (gamepad1.y) {
                robot.intake.UP();
            } else if (gamepad1.a) {
                robot.intake.DOWN();
            }

        }
        robot.stopAll();


    }

}



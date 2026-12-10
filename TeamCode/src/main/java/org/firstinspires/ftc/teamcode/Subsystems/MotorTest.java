package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Motor Test", group = "Test")
public class MotorTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        DcMotor fl = hardwareMap.get(DcMotor.class, "fl");
        DcMotor fr = hardwareMap.get(DcMotor.class, "fr");
        DcMotor bl = hardwareMap.get(DcMotor.class, "bl");
        DcMotor br = hardwareMap.get(DcMotor.class, "br");

        for (DcMotor m : new DcMotor[]{fl, fr, bl, br}) {
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setDirection(DcMotor.Direction.FORWARD);   // todas igual para comparar
        }

        waitForStart();
        while (opModeIsActive()) {
            fl.setPower(gamepad1.x ? 0.3 : 0);
            fr.setPower(gamepad1.y ? 0.3 : 0);
            bl.setPower(gamepad1.a ? 0.3 : 0);
            br.setPower(gamepad1.b ? 0.3 : 0);

            telemetry.addLine("X=fl  Y=fr  A=bl  B=br  (potencia 0.3)");
            telemetry.addData("Encoders", "fl %d  fr %d  bl %d  br %d",
                    fl.getCurrentPosition(), fr.getCurrentPosition(),
                    bl.getCurrentPosition(), br.getCurrentPosition());
            telemetry.update();
        }
    }
}
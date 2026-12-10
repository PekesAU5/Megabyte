package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Ground.IntakeConstants;

public class IntakeSubsystem {



    private final DcMotor intakeMotor;

    private final Servo leftflowerServo;

    private final Servo rightflowerServo;


    public IntakeSubsystem(HardwareMap hw) {

        intakeMotor = hw.get(DcMotor.class, "intake");
        leftflowerServo = hw.get(Servo.class, "lservo");
        rightflowerServo = hw.get(Servo.class, "rservo");

        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        leftflowerServo.setDirection(Servo.Direction.REVERSE);
        rightflowerServo.setDirection(Servo.Direction.FORWARD);


        leftflowerServo.scaleRange(0, 1);
        rightflowerServo.scaleRange(0, 1);
    }

    public void setPositionDegrees(double degrees, Servo servo){
        double pos = Math.max(0.0,
                Math.min(1.0,degrees/ IntakeConstants.SERVO_MAX));
        servo.setPosition(pos);
    }
    public void resetservo(){
        setPositionDegrees(0, leftflowerServo);
        setPositionDegrees(0, rightflowerServo);
    }

    public void setPower(double power) { intakeMotor.setPower(power); }

    public void in(double power) { intakeMotor.setPower(Math.abs(power)); }
    public void out(double power) { intakeMotor.setPower(-Math.abs(power)); }

    public void UP(){
        setPositionDegrees(0, leftflowerServo);
        setPositionDegrees(0, rightflowerServo);
    }
    public void DOWN(){

        setPositionDegrees(160, leftflowerServo);
        setPositionDegrees(160, rightflowerServo);
    }
    public void stop(){ intakeMotor.setPower(0); }
}

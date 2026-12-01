package org.firstinspires.ftc.teamcode.Subsystems;

import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_ACTIVE;
import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_REVERSE;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Ground.TransferConstants;

public class TransferSubsystem {
    public static final double SERVO_CLOSE = 0;
    public static final double SERVO_OPEN = 300;
    private final Servo leftServo;

    private final DcMotor motor;
    public TransferSubsystem(HardwareMap hw) {
        leftServo = hw.get(Servo.class, "transferservo");
        motor = hw.get(DcMotor.class, "transfer");


        leftServo.setDirection(Servo.Direction.FORWARD);
        leftServo.scaleRange(0, 300);
    }

    public void resetServo() {
        setPositionDegrees(0);
    }
    public void setServoAngle(double angle) {
        leftServo.setPosition(angle);
    }

    public void activateTransfer() {
        motor.setPower(TRANSFER_ACTIVE);
    }

    public void reverseTransfer() {
        motor.setPower(TRANSFER_REVERSE);
    }

    public void stopTransfer(){
        motor.setPower(0);
    }

    public void setPositionDegrees(double degrees){

        double pos = Math.max(0.0,
                Math.min(1.0,degrees/ TransferConstants.SERVO_MAX));
        leftServo.setPosition(pos);
    }

    public void OPEN() {setServoAngle(SERVO_OPEN);}
    public void CLOSE(){ setServoAngle(SERVO_CLOSE);}


}

package org.firstinspires.ftc.teamcode.Subsystems;


import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_INTAKEPOWER;
import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_REVERSE;
import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_SHOOTPOWER;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Ground.TransferConstants;

public class TransferSubsystem {
    public static final double SERVO_CLOSE = 0;
    public static final double SERVO_OPEN = 300;
    private final Servo leftServo;

    private final DcMotor motor;

    private ElapsedTime runtime = new ElapsedTime();
    public TransferSubsystem(HardwareMap hw) {
        leftServo = hw.get(Servo.class, "transferservo");
        motor = hw.get(DcMotor.class, "transfer");

motor.setDirection(DcMotorSimple.Direction.REVERSE);
        leftServo.setDirection(Servo.Direction.FORWARD);


    }

    public void activateIntakeTransfer() {
        motor.setPower(TRANSFER_INTAKEPOWER);
    }
    public void resetServo() {
        setPositionDegrees(0);
    }


    public void activateShootTransfer() {
        motor.setPower(TRANSFER_SHOOTPOWER);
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

    public void OPEN() {

        setPositionDegrees(TransferConstants.SERVO_OPEN);

    }
    public void CLOSE(){ setPositionDegrees(TransferConstants.SERVO_CLOSE);}


}

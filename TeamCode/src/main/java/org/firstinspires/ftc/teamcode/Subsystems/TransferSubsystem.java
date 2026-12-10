package org.firstinspires.ftc.teamcode.Subsystems;


import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_INTAKEPOWER;
import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_REVERSE;
import static org.firstinspires.ftc.teamcode.Ground.TransferConstants.TRANSFER_SHOOTPOWER;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Ground.TransferConstants;

public class TransferSubsystem {
    public static double SERVO_CLOSE = 160;
    public static double SERVO_OPEN = 200;
    private final Servo servo;

    private final DcMotor motor;

    private ElapsedTime runtime = new ElapsedTime();
    public TransferSubsystem(HardwareMap hw) {
        servo = hw.get(Servo.class, "tservo");
        motor = hw.get(DcMotor.class, "transfer");

motor.setDirection(DcMotor.Direction.REVERSE);
        servo.setDirection(Servo.Direction.FORWARD);


    }

    public void activateIntakeTransfer() {
        motor.setPower(TRANSFER_INTAKEPOWER);
    }
    public void resetServo() {CLOSE();}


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
        servo.setPosition(pos);
    }

    public void OPEN() {

        setPositionDegrees(SERVO_OPEN);

    }
    public void CLOSE(){ setPositionDegrees(SERVO_CLOSE);}

    public double getServoPosition(){
        return servo.getPosition();
    }

}

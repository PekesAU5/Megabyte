package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Ground.ShooterConstants;

public class ShooterSubsystem {

    private final DcMotorEx ShooterMotor;

    public ShooterSubsystem(HardwareMap hw){
        ShooterMotor = hw.get(DcMotorEx.class, "shooter");
        ShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        ShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        ShooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setShooterPower(double shooterpower) {
        ShooterMotor.setPower(ShooterConstants.SHOOTER_POWER);
    }
    public void stop(){
        ShooterMotor.setPower(0);
    }
    public double getPower(){ return ShooterMotor.getPower(); }

    public double getVelocity(){
        return ShooterMotor.getVelocity();
    }
    public double getRPM(){
        return ShooterMotor.getVelocity() / ShooterConstants.TICKS_PER_REV * 60 / ShooterConstants.GEAR_RATIO;
    }
    }

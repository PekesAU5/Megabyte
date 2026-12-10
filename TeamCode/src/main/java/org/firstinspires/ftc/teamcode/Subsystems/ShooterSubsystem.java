package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.Ground.ShooterConstants;

public class ShooterSubsystem {

    private final DcMotorEx ShooterMotor;
    private final VoltageSensor battery;

    private final ElapsedTime pidfTimer = new ElapsedTime();
    private double filteredVoltage = ShooterConstants.NOMINAL_VOLTAGE;
    private double voltageScale = 1.0;
    private double appliedScale = -1;

    double power = 0;
    public ShooterSubsystem(HardwareMap hw){
        ShooterMotor = hw.get(DcMotorEx.class, "shooter");
        ShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        ShooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        ShooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        battery = hw.voltageSensor.iterator().next();
        filteredVoltage = battery.getVoltage();

        applyPIDF();
    }

    public void update() {
        double voltage = battery.getVoltage();
        if (voltage > 10.0) {
            filteredVoltage += (voltage - filteredVoltage) * ShooterConstants.VOLTAGE_FILTER;
        }

        voltageScale = ShooterConstants.NOMINAL_VOLTAGE / filteredVoltage;
        voltageScale = Math.max(ShooterConstants.MIN_SCALE, Math.min(ShooterConstants.MAX_SCALE, voltageScale));

        if (pidfTimer.seconds() > 0.25 && Math.abs(voltageScale - appliedScale) > 0.01) {
            pidfTimer.reset();
            applyPIDF();
        }
    }

    private void applyPIDF() {
        ShooterMotor.setVelocityPIDFCoefficients(
                ShooterConstants.P * voltageScale,
                ShooterConstants.I * voltageScale,
                ShooterConstants.D * voltageScale,
                ShooterConstants.F * voltageScale);
        appliedScale = voltageScale;
    }

    public void setShooterPower(double power) {
        this.power = power;

        ShooterMotor.setVelocity(RPMtoVel(ShooterConstants.powertorpm(power)));
    }
    public void stop(){
        setShooterPower(0);
    }
    public double getPower(){ return ShooterMotor.getPower(); }

    public double getVelocity(){
        return ShooterMotor.getVelocity();
    }
    public double getRPM(){
        return ShooterMotor.getVelocity() / ShooterConstants.TICKS_PER_REV * 60 / ShooterConstants.GEAR_RATIO;
    }


    public boolean inToleranceRPM(){
        return power > 0 && Math.abs(getRPM() - ShooterConstants.powertorpm(power)) < 200;
    }

    public double RPMtoVel (double RPM){
        return RPM * ShooterConstants.TICKS_PER_REV * ShooterConstants.GEAR_RATIO / 60;
    }

    public double getTargetRPM() {
        return ShooterConstants.powertorpm(power);
    }

    public DcMotor.RunMode getMode() {
        return ShooterMotor.getMode();
    }

    public PIDFCoefficients getPIDF() {
        return ShooterMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public double getCurrentAmps() {
        return ShooterMotor.getCurrent(CurrentUnit.AMPS);
    }

    public double getBatteryVoltage() {
        return filteredVoltage;
    }

    public double getVoltageScale() {
        return voltageScale;
    }
}
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.ElapsedTime;

/** Simple PID controller. Call calculate(error) every loop. */
public class PIDController {

    private final double kP, kI, kD;
    private final double integralLimit;

    private double integral = 0;
    private double lastError = 0;
    private boolean first = true;
    private final ElapsedTime timer = new ElapsedTime();

    public PIDController(double kP, double kI, double kD, double integralLimit) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.integralLimit = integralLimit;
    }

    public void reset() {
        integral = 0;
        lastError = 0;
        first = true;
        timer.reset();
    }

    public double calculate(double error) {
        double dt = timer.seconds();
        timer.reset();

        double derivative = 0;
        if (!first && dt > 0) {
            integral += error * dt;
            integral = Math.max(-integralLimit, Math.min(integralLimit, integral));
            derivative = (error - lastError) / dt;
        }
        first = false;
        lastError = error;

        return kP * error + kI * integral + kD * derivative;
    }

    /** Wraps an angle difference into the range -180..180 degrees. */
    public static double angleWrap(double degrees) {
        while (degrees > 180) degrees -= 360;
        while (degrees < -180) degrees += 360;
        return degrees;
    }
}

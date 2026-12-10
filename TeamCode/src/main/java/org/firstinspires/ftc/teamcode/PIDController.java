package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.util.ElapsedTime;

/**
 *   pid.reset();                         // al empezar cada movimiento
 *   double salida = pid.calculate(error); // en cada ciclo del loop
 */
public class PIDController {

    private double kP, kI, kD;
    private final double integralLimit;   // máximo que puede aportar el término I (anti-windup)

    private double integral = 0;
    private double lastError = 0;
    private boolean firstRun = true;

    private final ElapsedTime timer = new ElapsedTime();

    /**
     * @param kP            ganancia proporcional
     * @param kI            ganancia integral
     * @param kD            ganancia derivativa
     * @param integralLimit límite de la salida del término I (por ejemplo 0.5)
     */
    public PIDController(double kP, double kI, double kD, double integralLimit) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.integralLimit = Math.abs(integralLimit);
    }

    /** Llama esto antes de cada movimiento nuevo para borrar la "memoria" del PID. */
    public void reset() {
        integral = 0;
        lastError = 0;
        firstRun = true;
        timer.reset();
    }

    /**
     * Calcula la salida del PID.
     * @param error objetivo - medición actual
     * @return salida (P + I + D)
     */
    public double calculate(double error) {
        double dt = timer.seconds();
        timer.reset();

        // Primer ciclo: no hay dt ni error anterior válido
        if (firstRun || dt <= 0 || dt > 0.5) {
            firstRun = false;
            lastError = error;
            return kP * error;
        }

        // Integral, limitada para que no se acumule de más (anti-windup)
        integral += error * dt;
        if (kI != 0) {
            double maxIntegral = integralLimit / Math.abs(kI);
            integral = Math.max(-maxIntegral, Math.min(maxIntegral, integral));
        }

        // Derivada
        double derivative = (error - lastError) / dt;
        lastError = error;

        return kP * error + kI * integral + kD * derivative;
    }

    /** Cambia las ganancias en tiempo real (útil con FTC Dashboard). */
    public void setGains(double kP, double kI, double kD) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
    }

    /** Normaliza un ángulo en grados al rango [-180, 180]. */
    public static double angleWrap(double degrees) {
        while (degrees > 180)  degrees -= 360;
        while (degrees < -180) degrees += 360;
        return degrees;
    }
}
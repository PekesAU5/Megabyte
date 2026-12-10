package org.firstinspires.ftc.teamcode.Ground;

public class   ShooterConstants {public static double SHOOTER_POWER= 1;
    public static  double TICKS_PER_REV = 28.0;

    public static  double GEAR_RATIO = 1.0;
    public static double P = 40;
    public static double I = 0.0;
    public static double D = 0.0;
    public static double F = 19.8;

    public static double NOMINAL_VOLTAGE = 12.5;
    public static double VOLTAGE_FILTER = 0.05;
    public static double MIN_SCALE = 0.8;
    public static double MAX_SCALE = 1.3;


    public static double MAX_RPM = 3550;   // el que midas




    public static double powertorpm(double power){
        return power * MAX_RPM;
    }
}

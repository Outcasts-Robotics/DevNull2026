package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

// Class for Panels configurables
@Configurable
public class Configuration {
    public static double SHOOTER_KP = 18;
    public static double SHOOTER_KI = 1.5;
    public static double SHOOTER_KD = .8;
    public static double SHOOTER_KF = .5;
    public static double SHOOTER_TEST_COEFF = .6;
    public static double SHOOTER_OPTIMAL_RPM =  300;         ;

    public static double SHOOTER_SERVO_OPEN_POS = .35;
    public static double SHOOTER_SERVO_CLOSE_POS = 0.15;

    // Transfer

    public static double TRANSFER_POWER_DEFAULT = 0.75;

    // Intake
    public static double INTAKE_MAX_POWER = 0.9;
    public static double INTAKE_POWER = .75;
    public static double INTAKE_POWER_INCREMENT = 0.05;

    // General TeleOp

    public static double TELEOP_STARTING_HEADING_RADIANS = Math.PI/2;



}

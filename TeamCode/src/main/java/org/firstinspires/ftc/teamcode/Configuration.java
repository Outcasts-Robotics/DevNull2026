package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

// Class for Panels configurables
@Configurable
public class Configuration {

    public static final double DISTANCE_THRESHHOLD = 50 ; //inches

    public static double SHOOTER_KP = 25;
    public static double SHOOTER_KI = 1.4;
    public static double SHOOTER_KD = .3;

    public static double SHOOTER_KF = .5;
    public static double SHOOTER_TEST_COEFF = .6;
    public static double SHOOTER_OPTIMAL_RPM =  260;
    public static double SHOOTER_DEBUGGING_RPM = 260;

    public static double SHOOTER_SERVO_OPEN_POS = .35;
    public static double SHOOTER_SERVO_CLOSE_POS = 0.15;

    // Transfer

    public static double TRANSFER_POWER_DEFAULT = 0.75;

    // Intake
    public static double INTAKE_MAX_POWER = 0.9;
    public static double INTAKE_POWER = 0.75;
    public static double INTAKE_POWER_INCREMENT = 0.05;

    // General TeleOp

    public static double TELEOP_STARTING_HEADING_RADIANS = 0;

    // Offsets: Away from driver 0; Toward: add pi, Pointing right of driver: -pi/2, to left of driver + pi/2


    //Lights

    public static final double PURPLE_LED_POS = .656;
    public static final double BLUE_LED_POS = .4;

    public static final double RED_LED_POS = .29;

    public static final double GREEN_LED_POS = .5;

    public static final int GREEN_TIME = 2;

    // Flower mech

    public static final double FLOWER_MECH_UP = 0;

    public static final double FLOWER_MECH_NEUTRAL = .73;

    public static final double FLOWER_MECH_LOW = .5;




}

package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

import org.opencv.core.Mat;

// Class for Panels configurables
@Configurable
public class Configuration {
    public static double SHOOTER_KP = 18;
    public static double SHOOTER_KI = 1.5;
    public static double SHOOTER_KD = .8;
    public static double SHOOTER_KF = .5;
    public static double SHOOTER_TEST_COEFF = .6;

    // Transfer

    public static double TRANSFER_POWER_DEFAULT = 0.75;

    // Intake
    public static double INTAKE_MAX_POWER = 0.9;
    public static double INTAKE_POWER = .7;
    public static double INTAKE_POWER_INCREMENT = 0.05;

    // General TeleOp

    public static double TELEOP_STARTING_HEADING_RADIANS = Math.PI/2;

}

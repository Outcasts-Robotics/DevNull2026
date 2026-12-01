package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

// Class for Panels configurables
@Configurable
public class Configuration {
    public static double SHOOTER_KP = 18;
    public static double SHOOTER_KI = 1.5;
    public static double SHOOTER_KD = .8;
    public static double SHOOTER_KF = .5;
    public static double shooterTestCoeff = .6;

    public static double transferPowerDefault = .75;
}

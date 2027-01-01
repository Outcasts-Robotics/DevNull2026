package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Configuration;
import org.firstinspires.ftc.teamcode.Trackables;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class QoL {

    private final Servo brightLight;
    private final Gamepad gamepad;
    private final Localizer localizer;

    private final ElapsedTime greenTimer = new ElapsedTime();
    private Trackables.ShooterState lastShooterState = Trackables.ShooterState.DEFAULT;
    private boolean showGreen = false;
    private boolean lastRumble = false;

    public QoL(HardwareMap hardwareMap, Gamepad gamepad, Localizer localizer) {
        brightLight = hardwareMap.get(Servo.class, "brightLight");
        this.gamepad = gamepad;
        this.localizer = localizer;

        brightLight.setPosition(Configuration.PURPLE_LED_POS);
    }

    public void update() {
        Pose currentPose = localizer.pose();

        Pose target = new Pose(0, 0);
        switch (Trackables.side) {
            case RED:
                target = Constants.redGoalsPoses[currentPose.x() < 72 ? 0 : 1];
                break;
            case BLUE:
                target = Constants.blueGoalsPoses[currentPose.x() > 72 ? 0 : 1];
                break;
        }

        double distance = Math.hypot(target.x() - currentPose.x(), target.y() - currentPose.y());

        if (distance > Configuration.DISTANCE_THRESHHOLD && Trackables.state == Trackables.ShooterState.REV_UP && !lastRumble) {
            gamepad.rumble(500);
            lastRumble = true;
        } else if (lastRumble && Trackables.state != Trackables.ShooterState.REV_UP) {
            lastRumble = false;
        }

        updateLights();
    }

    private void updateLights() {
        Trackables.ShooterState currentState = Trackables.state;

        if (lastShooterState == Trackables.ShooterState.SHOOT
                && (currentState == Trackables.ShooterState.SLOW_DOWN || currentState == Trackables.ShooterState.DEFAULT)) {
            greenTimer.reset();
            showGreen = true;
        }
        lastShooterState = currentState;

        if (currentState == Trackables.ShooterState.REV_UP || currentState == Trackables.ShooterState.SHOOT) {
            showGreen = false;
            brightLight.setPosition(Configuration.RED_LED_POS);
        } else if (showGreen && greenTimer.seconds() < Configuration.GREEN_TIME) {
            brightLight.setPosition(Configuration.GREEN_LED_POS);
        } else {
            showGreen = false;
            brightLight.setPosition(Configuration.PURPLE_LED_POS);
        }
    }
}

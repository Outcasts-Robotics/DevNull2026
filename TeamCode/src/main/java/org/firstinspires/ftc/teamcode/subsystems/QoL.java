package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Configuration;
import org.firstinspires.ftc.teamcode.Trackables;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.function.DoubleSupplier;

public class QoL {

    Servo brightLight;
    Gamepad gamepad;
    Localizer localizer;

    boolean lastRumble;

    QoL(HardwareMap hardwareMap, Gamepad gamepad, Localizer localizer){
        brightLight = hardwareMap.get(Servo.class, "brightLight");
        this.gamepad = gamepad;
        this.localizer = localizer;
    }

    public void update(){
        localizer.update();
        Pose currentPose = localizer.pose();
        double distance = 0;

        Pose target = new Pose(0,0);
        switch(Trackables.side){
            case RED:
                target = Constants.redGoalsPoses[currentPose.x() < 72 ? 0 : 1 ];
                break;
            case BLUE:
                target = Constants.blueGoalsPoses[currentPose.x() > 72 ? 0 : 1];

        }

        distance = Math.hypot(target.x() - currentPose.x(), target.y() -currentPose.y());

        if(distance > Configuration.DISTANCE_THRESHHOLD && Trackables.state == Trackables.ShooterState.REV_UP && !lastRumble){
            gamepad.rumble(500);
            lastRumble = true;
        }else if(lastRumble && Trackables.state != Trackables.ShooterState.REV_UP){
            lastRumble = false;
        }



    }
}

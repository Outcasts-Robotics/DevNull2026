package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Configuration;

public class FlowerMech {
    Servo mechServo;

    String position = "top";

    public FlowerMech(HardwareMap hardwareMap){
        mechServo = hardwareMap.get(Servo.class,"flowerMech");
        mechServo.setPosition(Configuration.FLOWER_MECH_UP);
    }


    public String getPosition(){
        return position;
    }

    public void goTop(){
        mechServo.setPosition(Configuration.FLOWER_MECH_UP);
        position = "top";
    }
    public void goBottom(){
        mechServo.setPosition(Configuration.FLOWER_MECH_LOW);
        position = "bottom";
    }
    public void goMiddle(){
        mechServo.setPosition(Configuration.FLOWER_MECH_NEUTRAL);
        position = "middle";
    }


}

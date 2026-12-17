package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@TeleOp
public class servotestnew extends OpMode {
    Shooter shooter;
    TransferNewish transferNewish;
    Intake intake;
    @Override
    public void init() {
        transferNewish = new TransferNewish(hardwareMap);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, transferNewish, intake);
    }

    @Override
    public void loop() {
        if(gamepad1.leftTriggerWasPressed()){
            shooter.gateServo.setPosition(Configuration.SHOOTER_SERVO_CLOSE_POS);
        } else if (gamepad1.rightTriggerWasPressed()) {
            shooter.gateServo.setPosition(Configuration.SHOOTER_SERVO_OPEN_POS);
        }
    }
}

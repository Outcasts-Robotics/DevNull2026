package org.firstinspires.ftc.teamcode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@TeleOp(name = "Test turret here!" , group = "TeleOp")
public class TurretTesting extends OpMode {
    Shooter shooter;
    TransferNewish transfer;
    Intake intake;
    TelemetryManager ptem;

    double testY = 36.0;
    double testX = 36.0;
    double stepSize = 12.0;
    Pose testPose = new Pose(testX, testY);

    @Override
    public void init() {
        transfer = new TransferNewish(hardwareMap);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, transfer, intake);
        ptem = PanelsTelemetry.INSTANCE.getTelemetry();

        shooter.setAngleZero();
        shooter.setTurretAngle(1);

    }

    @Override
    public void loop() {

        if(gamepad1.left_bumper){
            shooter.setTurretAngle(Math.min(shooter.getCurrentTurretAngle() + 4.5, 90));
        }else if(gamepad1.right_bumper){
            shooter.setTurretAngle(Math.max(shooter.getCurrentTurretAngle() - 4.5, -90));
        }

         /*
         code below is STRICT POSITION SETTING
         each one is angled to a corner of the field, set to be targetting BLUE hive.
         */
        if (gamepad1.leftTriggerWasPressed()) {
            testPose = new Pose(36, 108);
        } else if (gamepad1.leftBumperWasPressed()) {
            testPose = new Pose(36, 36);
        } else if (gamepad1.rightTriggerWasPressed()) {
            testPose = new Pose(108, 108);
        } else if (gamepad1.rightBumperWasPressed()) {
            testPose = new Pose(108, 36);
        }

        /*
         code below is changing position (x, y) manually
         dpad up = y increases
         dpad down = y decreases
         dpad right = x increases
         dpad left = x decreases
         */
        if (gamepad1.dpadUpWasPressed()) {
            testY += stepSize;
        } else if (gamepad1.dpadDownWasPressed()) {
            testY -= stepSize;
        } else if (gamepad1.dpadRightWasPressed()) {
            testX += stepSize;
        } else if (gamepad1.dpadLeftWasPressed()) {
            testX -= stepSize;
        }

        if (gamepad1.crossWasPressed())
        {
            shooter.toggleAutoAim();
        }

        shooter.autoAim(testPose);

        ptem.addData("tickd", shooter.getCurrentTick());
        ptem.addData("angle", shooter.getCurrentTurretAngle());
        ptem.addData("auto aim status", shooter.isAutoAimEnabled());
        ptem.addData("testing X value", testX);
        ptem.addData("testing Y value", testY);
        shooter.update();
        ptem.update();




    }
}

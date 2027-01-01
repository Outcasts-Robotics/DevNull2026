package org.firstinspires.ftc.teamcode;

import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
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

    FieldManager field;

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
        field = PanelsField.INSTANCE.getField();

        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());

        shooter.setAngleZero();
        shooter.setTurretAngle(1);
    }

    @Override
    public void loop() {

        if (!shooter.isAutoAimEnabled()) {
            if(gamepad1.left_bumper){
                shooter.setTurretAngle(Math.min(shooter.getCurrentTurretAngle() + 6.75, 140));
            }else if(gamepad1.right_bumper){
                shooter.setTurretAngle(Math.max(shooter.getCurrentTurretAngle() - 6.75, -140));
            }
        } else
        {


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


        }

        if (gamepad1.crossWasPressed())
        {
            shooter.toggleAutoAim();
        }
        field.setCurrentFill("FFFFFF");
        field.setCursorX(testX);
        field.setCursorY(testY);

        field.circle(4);
        field.line(testX + 12 * Math.cos(shooter.getCurrentTurretAngle()/ Math.PI * 180),
                testY + 12 * Math.sin(shooter.getCurrentTurretAngle() / Math.PI * 180));

        shooter.autoAim(testPose);
        shooter.update();

        ptem.addData("tickd", shooter.getCurrentTick());
        ptem.addData("angle", shooter.getCurrentTurretAngle());
        ptem.addData("auto aim status", shooter.isAutoAimEnabled());
        ptem.addData("testing X value", testX);
        ptem.addData("testing Y value", testY);
        ptem.addData("target angle", shooter.getCurrentTurretAngle());
        telemetry.addData("autoaim", shooter.isAutoAimEnabled());
        ptem.update();
        field.update();




    }
}

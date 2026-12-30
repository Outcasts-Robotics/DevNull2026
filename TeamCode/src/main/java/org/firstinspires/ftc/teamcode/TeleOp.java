package org.firstinspires.ftc.teamcode;

import android.provider.Settings;

import com.bylazar.field.Canvas;
import com.bylazar.field.Circle;
import com.bylazar.field.FieldManager;
import com.bylazar.field.FieldPresetParams;
import com.bylazar.field.Line;
import com.bylazar.field.PanelsField;
import com.bylazar.field.Style;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.robot.RobotState;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Trackables.RobotTaskState;
import org.firstinspires.ftc.teamcode.Trackables.ShooterState;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;
import org.opencv.core.Point;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(group = "Actual TeleOp", name = "Actual Teleop")
public class TeleOp extends OpMode {
    Shooter launcher;
    TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    TransferNewish transfer;
    Intake intake;
    Drive drive;

    PinpointLocalizer localizer;

    FieldManager field = PanelsField.INSTANCE.getField();

    @Override
    public void init() {
        Trackables.state = ShooterState.DEFAULT;
        Trackables.robotState = RobotTaskState.DEFAULT;

        localizer = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);
        localizer.reset();
        localizer.setHeading(Configuration.TELEOP_STARTING_HEADING_RADIANS);

        transfer = new TransferNewish(hardwareMap);
        intake = new Intake(hardwareMap);
        drive = new Drive(hardwareMap, () -> localizer.pose().heading());
        launcher = new Shooter(hardwareMap, transfer, intake);


        panelsTelemetry.addLine("Init complete");
        field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());

        panelsTelemetry.addLine("Left-Trigger = intake + transfer");
        panelsTelemetry.addLine("Left Bumper = outtake + reverse transfer");
        panelsTelemetry.addLine("Right-Trigger = field centric");
        panelsTelemetry.addLine("Right Bumper = yaw reset");
        panelsTelemetry.addLine("Circle = Shoot ball");
        panelsTelemetry.addLine("Square = increase RPM");
        panelsTelemetry.addLine("Triangle = decrease RPM");
        panelsTelemetry.update();



    }

    @Override
    public void loop() {
        localizer.update();

        boolean isRobotIdle = (Trackables.state == ShooterState.DEFAULT
                && Trackables.robotState == RobotTaskState.DEFAULT);

        if (isRobotIdle) {
            if (gamepad1.left_trigger_pressed) {
                intake.intake();
                transfer.requestPower(0.7);
            } else if (gamepad1.left_bumper) {
                intake.outtake();
                transfer.requestPower(-0.7);
            } else {
                intake.stop();
                transfer.stop();
            }
        }

        if (gamepad1.rightTriggerWasPressed()) {
            drive.toggleFieldCentric();
        }
        if (gamepad1.rightBumperWasPressed()) {
            localizer.reset();
        }

        if (gamepad1.circleWasPressed() && isRobotIdle) {
            launcher.triggerLaunchSequence();
        }

        if (gamepad1.squareWasPressed()) {
            launcher.increaseRPM();
        }

        if (gamepad1.triangleWasPressed()) {
            launcher.decreaseRPM();
        }
        localizer.update();


        drive.control(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        intake.update();
        launcher.update();
        transfer.update();

        telemetry.addData("Target Shooter RPM", launcher.getTargetRPM());
        telemetry.addData("Shooter RPM", launcher.getShooterRPM());

        panelsTelemetry.addData("Target Shooter RPM", launcher.getTargetRPM());
        panelsTelemetry.addData("Shooter RPM", launcher.getShooterRPM());

        telemetry.addData("Shooter State", Trackables.state);
        telemetry.addData("Robot State", Trackables.robotState);
        telemetry.addData("Transfer", transfer.getTgt());
        telemetry.addLine("Controls");

        telemetry.addLine("Left-Trigger = intake + transfer");
        telemetry.addLine("Left Bumper = outtake + reverse transfer");
        telemetry.addLine("Right-Trigger = field centric");
        telemetry.addLine("Right Bumper = yaw reset");
        telemetry.addLine("Circle = Shoot ball");
        telemetry.addLine("Square = increase RPM");
        telemetry.addLine("Triangle = decrease RPM");
        telemetry.addData("Gamepad left y stick value", -gamepad1.left_stick_y);
        telemetry.addData("Gamepad left x stick value", gamepad1.left_stick_x);
        telemetry.addData("Gamepad right x stick value", gamepad1.right_stick_x);
        telemetry.addData("field centric status", drive.isFieldCentric());

        double x = localizer.pose().x();
        double y = localizer.pose().y();
        double heading = localizer.pose().heading();
        double radius = 9.0; // Half of an 18" robot

        field.setStyle(new Style("#2563eb", "#3b82f6", 0.2));
        field.moveCursor(x, y);
        field.circle(radius);

        field.setStyle(new Style("#ffffff", "", 1.0));
        field.moveCursor(x, y);
        field.line(
                x + radius * Math.cos(heading),
                y + radius * Math.sin(heading)
        );

        field.update();


        telemetry.update();
        panelsTelemetry.update();
        telemetry.clear();

    }

    @Override
    public void stop() {
        if (launcher != null) {
            launcher.stopLaunchSequence();
        }
        if (transfer != null) {
            transfer.stop();
            transfer.update();
        }
        if (intake != null) {
            intake.stop();
            intake.update();
        }
    }
}

package org.firstinspires.ftc.teamcode;

import android.provider.Settings;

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
import org.firstinspires.ftc.teamcode.subsystems.QoL;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Trackables.RobotTaskState;
import org.firstinspires.ftc.teamcode.Trackables.ShooterState;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(group = "Actual TeleOp", name = "Actual Teleop")
public class TeleOp extends OpMode {
    Shooter launcher;
    TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    TransferNewish transfer;
    Intake intake;
    Drive drive;
    QoL qoL;

    PinpointLocalizer localizer;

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
        qoL = new QoL(hardwareMap, gamepad1, localizer);
        panelsTelemetry.addLine("Init complete");

        panelsTelemetry.addLine("Left-Trigger = intake + transfer");
        panelsTelemetry.addLine("Left Bumper = outtake + reverse transfer");
        panelsTelemetry.addLine("Right-Trigger = field centric");
        panelsTelemetry.addLine("Right Bumper = yaw reset");
        panelsTelemetry.addLine("Circle = Shoot ball");
        panelsTelemetry.addLine("Triangle = increase RPM");
        panelsTelemetry.addLine("Square = decrease RPM");




    }

    @Override
    public void init_loop() {
        panelsTelemetry.addLine("During init, use Cross to change side");
        panelsTelemetry.addData("Side" , Trackables.side.name());
        if(gamepad1.circleWasPressed()){
            Trackables.changeSide();
        }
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

        if (gamepad1.triangle) {
            launcher.increaseRPM();
        }

        if (gamepad1.square) {
            launcher.decreaseRPM();
        }

        if (gamepad1.crossWasPressed()) {
            launcher.toggleAutoAim();
        }



        drive.control(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        intake.update();
        launcher.update();
        transfer.update();
        qoL.update();

        telemetry.addData("Target Shooter RPM", launcher.getTargetRPM());
        telemetry.addData("Shooter RPM", launcher.getShooterRPM());

        panelsTelemetry.addData("Target Shooter RPM", launcher.getTargetRPM());
        panelsTelemetry.addData("Shooter RPM", launcher.getShooterRPM());
        telemetry.addData("Shooter State", Trackables.state);
        telemetry.addData("Robot State", Trackables.robotState);
        telemetry.addData("Transfer", transfer.getTgt());
        telemetry.addData("autoaim", launcher.isAutoAimEnabled());
        telemetry.addLine("Controls");

        telemetry.addLine("Left-Trigger = intake + transfer");
        telemetry.addLine("Left Bumper = outtake + reverse transfer");
        telemetry.addLine("Right-Trigger = field centric");
        telemetry.addLine("Right Bumper = yaw reset");
        telemetry.addLine("Circle = Shoot ball");
        telemetry.addLine("Square = increase RPM");
        telemetry.addLine("Triangle = decrease RPM");
        telemetry.addData("KP value", Configuration.SHOOTER_KP);
        telemetry.addData("KI value", Configuration.SHOOTER_KI);
        telemetry.addData("KD value", Configuration.SHOOTER_KD);
        telemetry.addData("KF value", Configuration.SHOOTER_KF);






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

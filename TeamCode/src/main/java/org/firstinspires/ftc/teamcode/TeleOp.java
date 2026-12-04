package org.firstinspires.ftc.teamcode;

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
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Trackables.RobotTaskState;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(group = "Actual TeleOp", name = "OpMode")
public class TeleOp extends OpMode {
    Shooter launcher;
    TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    Transfer transfer;
    Intake intake;
    Drive drive;

    PinpointLocalizer localizer;

    @Override
    public void init() {
        localizer = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);
        localizer.reset();
        localizer.setHeading(Configuration.TELEOP_STARTING_HEADING_RADIANS);

        transfer = new Transfer(hardwareMap);
        intake = new Intake(hardwareMap);
        drive = new Drive(hardwareMap, () -> localizer.pose().heading());
        launcher = new Shooter(hardwareMap, transfer);
        panelsTelemetry.addLine("Init complete");


    }

    @Override
    public void loop() {

        localizer.update();

        if (gamepad1.left_trigger_pressed && gamepad1.leftTriggerWasPressed() && Trackables.state  == Trackables.ShooterState.DEFAULT) {
            intake.intake();
            transfer.toggleMotor(.7);
        } else if (gamepad1.leftTriggerWasReleased()) {
            intake.stop();
            transfer.toggleOff();
        }

        if (gamepad1.leftBumperWasPressed() && gamepad1.left_bumper && Trackables.state == Trackables.ShooterState.DEFAULT) {
            intake.outtake();
            transfer.toggleMotor(- .7);
        } else if (gamepad1.leftBumperWasReleased()) {
            intake.stop();
            transfer.toggleOff();
        }

        if (gamepad1.rightTriggerWasPressed()) {
            drive.toggleFieldCentric();
        }
        if (gamepad1.rightBumperWasPressed()) {
            localizer.reset();
        }

        if (gamepad1.circleWasPressed() && Trackables.robotState == RobotTaskState.DEFAULT) {
            launcher.triggerLaunchSequence();
        }


        if (gamepad1.squareWasPressed()) {
            launcher.increaseRPM();
        }

        if (gamepad1.triangleWasPressed()) {
            launcher.decreaseRPM();
        }


        drive.control(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        transfer.update();
        intake.update();
        launcher.update();

        telemetry.addData("Target Shooter RPM", launcher.getTargetRPM());
        telemetry.addData("Shooter RPM", launcher.getShooterRPM());
        telemetry.addData("Shooter State", Trackables.state);
        telemetry.addData("Robot State", Trackables.robotState);

        telemetry.update();
        panelsTelemetry.update();
        telemetry.clear();

    }
}

package org.firstinspires.ftc.teamcode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.robot.RobotState;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Trackables.RobotTaskState;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(group = "Actual TeleOp", name= "OpMode")
public class TeleOp extends OpMode {
    Shooter launcher;
    TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    Trackables trackables;
    Transfer transfer;
    Intake intake;
    Drive drive;

    PinpointLocalizer localizer;

    RobotTaskState currentState = RobotTaskState.DEFAULT;
    @Override
    public void init() {
        localizer = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);
        localizer.reset();
        localizer.setHeading(Configuration.TELEOP_STARTING_HEADING_RADIANS);

        transfer = new Transfer(hardwareMap);
        intake = new Intake(hardwareMap);
        drive = new Drive(hardwareMap, () -> localizer.pose().heading());
        launcher = new Shooter(hardwareMap, transfer);
    }

    @Override
    public void loop() {

        localizer.update();

        if(gamepad1.left_trigger_pressed && gamepad1.leftTriggerWasPressed()){
            intake.intake();
            transfer.toggleMotor(.3);
        } else if( gamepad1.leftTriggerWasReleased()){
            intake.stop();
            transfer.toggleOff();
        }

        if(gamepad1.rightTriggerWasPressed()){
            drive.toggleFieldCentric();
        }
        if(gamepad1.rightBumperWasPressed()){
            localizer.reset();
        }



        drive.control(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        transfer.update();
        intake.update();
        launcher.update();

    }
}

package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Pedro-Driving", group = "Test")
public class DriveTestPedro extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.radians();
    private boolean fieldCentric = true;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(poseFactory.of(0, 0, 0));
        follower.update();

        telemetry.addLine("Pedro Driving Ready | D-RA (or A) = Toggle Mode | D-RT = Reset Yaw");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.rightStickButtonWasPressed() || gamepad1.aWasPressed()) {
            fieldCentric = !fieldCentric;
        }

        if (gamepad1.rightTriggerWasPressed()) {
            follower.setPose(poseFactory.of(follower.pose().x(), follower.pose().y(), 0));
        }

        double forward = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double turn = gamepad1.right_stick_x;

        if (fieldCentric) {
            DrivePowers powers = ManualDrive.fieldCentric(forward, strafe, turn, follower.pose().heading());
            follower.manual(powers);
        } else {
            follower.manual(forward, strafe, turn);
        }

        follower.update();

        telemetry.addData("Drive Mode", fieldCentric ? "Field-Centric" : "Robot-Centric");
        telemetry.addData("X (in)", "%.2f", follower.pose().x());
        telemetry.addData("Y (in)", "%.2f", follower.pose().y());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(follower.pose().heading()));
        telemetry.update();
    }
}

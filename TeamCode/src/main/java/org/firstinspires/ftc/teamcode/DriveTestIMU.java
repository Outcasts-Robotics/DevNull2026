package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.subsystems.Drive;

@TeleOp(name = "IMU-Driving", group = "Test")
public class DriveTestIMU extends OpMode {
    private Drive drive;
    private IMU imu;

    private boolean prevToggleButton = false;
    private boolean prevResetButton = false;

    @Override
    public void init() {

        imu = hardwareMap.get(IMU.class, "imu");

        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD // will change both of these depending on how we built it
        ));
        imu.initialize(parameters);
        drive = new Drive(hardwareMap, () -> imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));
    }

    @Override
    public void loop() {
        boolean currentToggleButton = gamepad1.a;

        if (currentToggleButton && !prevToggleButton)
        {
             drive.toggleFieldCentric();
        }
        prevToggleButton = currentToggleButton;

        boolean currentResetButton = gamepad1.right_trigger_pressed;
        if (currentResetButton && !prevResetButton)
        {
            imu.resetYaw();
        }
        prevResetButton = currentResetButton;

        drive.control(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
    }
}

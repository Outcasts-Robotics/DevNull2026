package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.subsystems.Drive;

@Autonomous
public class LeaveAuto extends LinearOpMode {

    Drive drive;

    @Override
    public void runOpMode() throws InterruptedException {
        drive = new Drive(hardwareMap, () -> 0);
        waitForStart();

        drive.control(.3, 0, 0);

        sleep(700);

        drive.control(0,.3,0);
        sleep(200);

        drive.control(0,0,0);




    }
}

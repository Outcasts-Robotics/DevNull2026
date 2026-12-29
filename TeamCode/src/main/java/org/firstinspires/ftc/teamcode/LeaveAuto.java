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
        drive.toggleFieldCentric();
        waitForStart();

        drive.control(.025, 0, 0);

        sleep(1000);

        drive.control(0,0,0);




    }
}

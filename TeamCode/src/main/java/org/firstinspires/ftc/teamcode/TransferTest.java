package org.firstinspires.ftc.teamcode;


import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Transfer;

@TeleOp
public class TransferTest extends OpMode {
    Transfer transfer;
    boolean isOn = false;

    @Override
    public void init() {
        transfer = new Transfer(hardwareMap);
    }

    public void loop() {
        transfer.update();

        for (String[] command : transfer.commands) {
            telemetry.addData("Command", command[0]);
            telemetry.addData("Parameters", command[1]);
        }
        telemetry.update();
        if (gamepad1.aWasPressed()) {
            if (isOn) {
                transfer.toggleOff();
                isOn = false;
            } else {
                transfer.toggleMotor(Configuration.TRANSFER_POWER_DEFAULT);
                isOn = true;
            }
        }

        if (gamepad1.bWasPressed()) {
            if (isOn) {
                transfer.toggleOff();
                isOn = false;
            } else {
                transfer.runTime(1.0, Configuration.TRANSFER_POWER_DEFAULT);
                isOn = true;
            }
        }
    }
}

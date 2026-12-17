package org.firstinspires.ftc.teamcode;


import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@TeleOp
public class TransferTest extends OpMode {
    TransferNewish transfer;
    boolean isOn = false;

    @Override
    public void init() {
        transfer = new TransferNewish(hardwareMap);
    }

    public void loop() {
        transfer.update();

        if (gamepad1.left_trigger_pressed) {
            transfer.requestPower(0.7);
        } else if (gamepad1.left_bumper) {
            transfer.requestPower(-0.7);
        } else {
            transfer.stop();
        }


        telemetry.update();



    }
}

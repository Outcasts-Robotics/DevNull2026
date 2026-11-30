package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Intake;

@TeleOp(name = "Intake testing", group = "Test")
public class IntakeTest extends OpMode {
    Intake intake;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        telemetry.addLine("Intake Testing Ready");
        telemetry.addLine("D-Left Analog Press = Outtake  D-Left Trigger = Intake  Hold none to stop");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.dpadUpWasPressed()) {
            intake.increaseMaxSpeed();
        }
        if (gamepad1.dpadDownWasPressed()) {
            intake.decreaseMaxSpeed();
        }

        double triggerInput = 0.0;
        if (gamepad1.left_stick_button) {
            intake.outtake(1.0);
        } else if (gamepad1.left_trigger > 0.1) {
            triggerInput = gamepad1.left_trigger;
            intake.intake(triggerInput);
        } else {
            intake.stop();
        }

        intake.update();

        telemetry.addData("Calibrated Max Speed", "%.2f", intake.getMaxSpeed());
        telemetry.addData("Trigger Input", "%.2f", triggerInput);
        telemetry.addData("Actual Motor Power", "%.2f", intake.getPower());
        telemetry.update();
    }
}

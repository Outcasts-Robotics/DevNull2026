package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;

@TeleOp(name = "Intake & Transfer Test", group = "Test")
public class DualIntakeTest extends OpMode {
    Intake intake;
    Transfer transfer;

    boolean transferActive = false;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);

        telemetry.addLine("Intake & Transfer Testing Ready");
        telemetry.addLine("Left Trigger = Intake | Left Stick Press = Outtake");
        telemetry.addLine("Right Trigger = Transfer In | Right Bumper = Transfer Out");
        telemetry.addLine("D-Pad Up/Down = Adjust Intake Max Speed");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.dpadUpWasPressed()) {
            intake.increasePower();
        }
        if (gamepad1.dpadDownWasPressed()) {
            intake.decreasePower();
        }

        double triggerInput = 0.0;
        if (gamepad1.left_stick_button) {
            intake.outtake();
        } else if (gamepad1.left_trigger > 0.1) {
            triggerInput = gamepad1.left_trigger;
            intake.intake();
        } else {
            intake.stop();
        }

        if (gamepad1.right_trigger > 0.1) {
            if (!transferActive) {
                transfer.clearCommands();
                transfer.toggleMotor(1.0);
                transferActive = true;
            }
        } else if (gamepad1.right_bumper) {
            if (!transferActive) {
                transfer.clearCommands();
                transfer.toggleMotor(-1.0);
                transferActive = true;
            }
        } else {
            if (transferActive) {
                transfer.clearCommands();
                transfer.toggleOff();
                transferActive = false;
            }
        }

        intake.update();
        transfer.update();

        telemetry.addData("Intake Calibrated Max", "%.2f", intake.getPower());
        telemetry.addData("Intake Trigger", "%.2f", triggerInput);
        telemetry.addData("Intake Actual Power", "%.2f", intake.getActualPower());
        telemetry.addData("Transfer Queue Size", transfer.getCommands().size());
        telemetry.update();
    }
}

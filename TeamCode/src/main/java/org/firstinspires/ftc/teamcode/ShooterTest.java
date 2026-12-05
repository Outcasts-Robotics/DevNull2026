package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@TeleOp(name = "Transfer & shooter test, full thing", group = "Test")
public class ShooterTest extends OpMode {

    private TransferNewish transfer;
    private Shooter shooter;
    Intake intake;
    private boolean manualTransferActive = false;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        transfer = new TransferNewish(hardwareMap);
        shooter = new Shooter(hardwareMap, transfer, intake);
        Trackables.state = Trackables.ShooterState.DEFAULT;

        telemetry.addLine("Ready: D1 Circle=Shoot  Sq/Tri=RPM  D2 LT/RT=Turret");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.circleWasPressed()) {
            shooter.triggerLaunchSequence();
        }
        if (gamepad1.squareWasPressed()) {
            shooter.increaseRPM();
        }
        if (gamepad1.triangleWasPressed()) {
            shooter.decreaseRPM();
        }

        if (gamepad1.optionsWasPressed()) { // THIS IS EMERGENCY STOP
            shooter.stopLaunchSequence();
            transfer.stop();
            manualTransferActive = false;
        }

        // shooter.manualTurret(gamepad2.left_trigger, gamepad2.right_trigger); // manual
        if (Trackables.state == Trackables.ShooterState.DEFAULT) {
            if (gamepad2.dpad_left) {
                transfer.requestPower(0.35);
                manualTransferActive = true;
            } else if (gamepad2.dpad_right) {
                transfer.requestPower(-0.35);
                manualTransferActive = true;
            } else if (gamepad2.x) {
                transfer.requestPower(0.85);
                manualTransferActive = true;
            } else if (manualTransferActive) {
                transfer.stop();
                manualTransferActive = false;
            }
        }

        shooter.update();
        transfer.update();

        telemetry.addData("Shooter State", shooter.getLauncherState());
        telemetry.addData("Target RPM", "%.1f", shooter.getTargetRPM());
        telemetry.addData("Actual RPM", "%.1f", shooter.getShooterRPM());
        telemetry.addData("RPM Error", "%.1f", shooter.getTargetRPM() - shooter.getShooterRPM());
        telemetry.update();
    }

    @Override
    public void stop() {
        Trackables.state = Trackables.ShooterState.DEFAULT;
        transfer.stop();
        shooter.update();
    }
}

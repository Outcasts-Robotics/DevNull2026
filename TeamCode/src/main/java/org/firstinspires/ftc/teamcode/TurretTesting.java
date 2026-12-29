package org.firstinspires.ftc.teamcode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;


public class TurretTesting extends OpMode {
    Shooter shooter;
    TransferNewish transfer;
    Intake intake;
    TelemetryManager ptem;
    @Override
    public void init() {
        transfer = new TransferNewish(hardwareMap);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap, transfer, intake);
        ptem = PanelsTelemetry.INSTANCE.getTelemetry();

    }

    @Override
    public void loop() {

        if(gamepad1.leftBumperWasPressed()){
            shooter.setTurretAngle(shooter.getCurrentTurretAngle() + 15);
        }else if(gamepad1.rightBumperWasPressed()){
            shooter.setTurretAngle(shooter.getCurrentTurretAngle() - 15);
        }

        ptem.addData("Angle", shooter.getCurrentTurretAngle());
        shooter.update();
        ptem.update();


    }
}

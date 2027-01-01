package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class TransferNewish {
    private final DcMotorEx transferMotor;
    private double requestedPower = 0.0;

    public TransferNewish(HardwareMap hardwareMap) {
        transferMotor = hardwareMap.get(DcMotorEx.class, Constants.transferName);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transferMotor.setPower(0);
    }

    public void requestPower(double power)
    {
       requestedPower = Math.max(-1.0, Math.min(1.0, power));
    }

    public void update() {
        transferMotor.setPower(requestedPower);
    }

    public void stop() {
        requestedPower = 0.0;
    }

    public double getTgt(){
        return requestedPower;
    }
}
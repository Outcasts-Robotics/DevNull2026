package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Configuration;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Intake {

    private final DcMotorEx intakeMotor;
    private double targetPower;
    private boolean isOn = false;
    private boolean isDirty = true;


    public Intake(HardwareMap hardwareMap) {

        intakeMotor = hardwareMap.get(DcMotorEx.class, Constants.intakeName);
        intakeMotor.setDirection(DcMotorEx.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        targetPower = Configuration.INTAKE_POWER;

    }

    public void intake() {
        targetPower = Math.abs(targetPower);
        isOn = true;
        isDirty = true;
    }

    public void outtake() {
        targetPower = -Math.abs(targetPower);
        isOn = true;
        isDirty = true;
    }

    public void stop() {
        isOn = false;
        isDirty = true;
    }

    public void increasePower() {
        if (targetPower > 0)
        {
            targetPower = Math.min(targetPower + Configuration.INTAKE_POWER_INCREMENT, Configuration.INTAKE_MAX_POWER);
        } else if (targetPower < 0)
        {
            targetPower = Math.max(targetPower - Configuration.INTAKE_POWER_INCREMENT, -Configuration.INTAKE_MAX_POWER);
        }
        isDirty = true;
    }

    public void decreasePower() {
        if (targetPower > 0) {
            targetPower = Math.max(targetPower - Configuration.INTAKE_POWER_INCREMENT, 0.1);
        } else if (targetPower < 0) {
            targetPower = Math.min(targetPower + Configuration.INTAKE_POWER_INCREMENT, -0.1);
        }
        isDirty = true;
    }

    public double getPower() {
        return targetPower;
    }

    public double getActualPower() {
        return isOn ? targetPower : 0.0;
    }


    public void update() {
        if (!isDirty) {
            return;
        }
        if (isOn) {
            intakeMotor.setPower(targetPower);
        } else {
            intakeMotor.setPower(0);
        }
        isDirty = false;
    }

    public void setManualPower(double power){
        intakeMotor.setPower(power);
    }
}

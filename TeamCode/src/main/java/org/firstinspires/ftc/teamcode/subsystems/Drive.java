package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.bylazar.telemetry.TelemetryManager;
import com.bylazar.telemetry.PanelsTelemetry;


import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import java.util.function.DoubleSupplier;

public class Drive {
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;
    TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    private final DoubleSupplier yawInRadProvider;
    private boolean fieldCentric = true;

    public Drive(HardwareMap hardwareMap, DoubleSupplier yawInRadProvider) {
        this.frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        this.frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        this.backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        this.backRight = hardwareMap.get(DcMotor.class, "backRight");
        this.yawInRadProvider = yawInRadProvider;

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void control(double forward, double strafe, double rotate) {
        if (fieldCentric) {
            double theta = Math.atan2(forward, strafe);
            double r = Math.hypot(strafe, forward);
            theta = AngleUnit.normalizeRadians(theta - yawInRadProvider.getAsDouble());

            forward = r * Math.sin(theta);
            strafe = r * Math.cos(theta);
        }

        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1.0);
        frontLeft.setPower((forward + strafe + rotate) / denominator);
        frontRight.setPower((forward - strafe - rotate) / denominator);
        backLeft.setPower((forward - strafe + rotate) / denominator);
        backRight.setPower((forward + strafe - rotate) / denominator);
//        panelsTelemetry.addLine("Front left power " + ((forward + strafe + rotate) / denominator));
//        panelsTelemetry.addLine("Front right power " + ((forward - strafe - rotate) / denominator));
//        panelsTelemetry.addLine("Back left power " + ((forward - strafe + rotate) / denominator));
//        panelsTelemetry.addLine("Back right power " + ((forward + strafe - rotate) / denominator));
    }

    public void toggleFieldCentric() {
        fieldCentric = !fieldCentric;
    }

    public boolean isFieldCentric() // getter method in case we need it later
    {
        return fieldCentric;
    }
}

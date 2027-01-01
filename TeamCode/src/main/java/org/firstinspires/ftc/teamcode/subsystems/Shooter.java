package org.firstinspires.ftc.teamcode.subsystems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Configuration;
import org.firstinspires.ftc.teamcode.Trackables;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

import java.util.ArrayList;

public class Shooter {
    private final DcMotorEx shooterMotor;
    private final DcMotorEx turretMotor;
    private final TransferNewish transfer;

    private final ElapsedTime launcherTimer = new ElapsedTime();
    private final ElapsedTime settleTimer = new ElapsedTime();
    private final ElapsedTime revTimeoutTimer = new ElapsedTime();

    private static final double SHOOTER_TICKS_PER_REV = 384.5;
    private static final double RPM_TOLERANCE = 3.0;
    private static final double RPM_STEP = 0.5;
    private double targetRPM =  Configuration.SHOOTER_OPTIMAL_RPM ; // Configuration.SHOOTER_OPTIMAL_RPM;

    public Servo gateServo;
    Intake intake;

    private boolean transferRunning = false;
    private boolean isAtTargetRPM = false;
    private boolean autoAimEnabled = false;

    private double currentTurretAngle = 0.0;

    private static final double MANUAL_TURRET_DEG_PER_LOOP = 1.5;

    private static final double SETTLE_TIME = 0.1;
    private static final double REV_TIMEOUT = 1.5;
    private static final double TRANSFER_DURATION = 1;
    private static final double HOLD_DURATION = 2.5;
    private static final double SLOWDOWN_DURATION = 0.4;

    public Shooter(HardwareMap hardwareMap, TransferNewish transfer, Intake intake) {
        this.transfer = transfer;
        shooterMotor = hardwareMap.get(DcMotorEx.class, Constants.shooterName);
        turretMotor = hardwareMap.tryGet(DcMotorEx.class, Constants.turretName);

        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterMotor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(
                        Configuration.SHOOTER_KP,
                        Configuration.SHOOTER_KI,
                        Configuration.SHOOTER_KD,
                        Configuration.SHOOTER_KF
                )
        );


        this.gateServo = hardwareMap.get(Servo.class, "gate");
        gateServo.setPosition(.2);
        gateServo.setPosition(Configuration.SHOOTER_SERVO_CLOSE_POS);

        this.intake = intake;

        if (turretMotor != null) {

            turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            turretMotor.setTargetPosition(0);
            turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            turretMotor.setPower(.35);
        }
    }

    public void update() {
        updateLauncherState();
    }

    public void updateLauncherState() {

        targetRPM =  Configuration.SHOOTER_DEBUGGING_RPM;
        switch (Trackables.state) {
            case DEFAULT:
                if (shooterMotor.getPower() != 0) {
                    shooterMotor.setPower(0);
                }
                break;

            case REV_UP:
                setShooterRPM(targetRPM);

                if (transfer != null) transfer.stop();

                if (Math.abs(getShooterRPM() - targetRPM) <= RPM_TOLERANCE) {
                    if (!isAtTargetRPM) {
                        isAtTargetRPM = true;
                        settleTimer.reset();
                    }
                } else {
                    isAtTargetRPM = false;
                }

                if ((isAtTargetRPM && settleTimer.seconds() >= SETTLE_TIME) || revTimeoutTimer.seconds() >= REV_TIMEOUT) {
                    Trackables.state = Trackables.ShooterState.SHOOT;
                    launcherTimer.reset();
                    intake.intake();
                    intake.setManualPower(.5);

                    intake.update();
                    if (transfer != null) {
                        double transferPower = Math.max(0.3, Math.min(0.85, (targetRPM / Configuration.SHOOTER_OPTIMAL_RPM) * 0.85));
                        gateServo.setPosition(Configuration.SHOOTER_SERVO_OPEN_POS);
                        transfer.requestPower(transferPower);
                    }
                    transferRunning = true;
                }
                break;

            case SHOOT:
                setShooterRPM(targetRPM);
                intake.intake();
                intake.update();

                if (transferRunning && launcherTimer.seconds() >= TRANSFER_DURATION) {
                    if (transfer != null) {
                        transfer.stop();
                        intake.stop();
                        intake.setManualPower(0);
                    }
                    transferRunning = false;

                }
                if (launcherTimer.seconds() >= HOLD_DURATION) {
                    Trackables.state = Trackables.ShooterState.SLOW_DOWN;
                    launcherTimer.reset();
                    gateServo.setPosition(Configuration.SHOOTER_SERVO_CLOSE_POS);
                }


                break;

            case SLOW_DOWN:
                setShooterRPM(targetRPM * 0.4);
                if (launcherTimer.seconds() >= SLOWDOWN_DURATION) {
                    shooterMotor.setPower(0);
                    Trackables.state = Trackables.ShooterState.DEFAULT;
                    if (Trackables.robotState == Trackables.RobotTaskState.SHOOT)
                       Trackables.robotState = Trackables.RobotTaskState.DEFAULT;
                }
                if (transfer != null)
                    transfer.stop();
                break;
        }
    }

    public void setShooterRPM(double rpm) {
        double ticksPerSecond = (rpm * SHOOTER_TICKS_PER_REV) / 60.0;
        shooterMotor.setVelocity(ticksPerSecond);
    }

    public double getShooterRPM() {
        return (shooterMotor.getVelocity() * 60.0) / SHOOTER_TICKS_PER_REV;
    }

    public void increaseRPM() {
        targetRPM = Math.min(Configuration.SHOOTER_OPTIMAL_RPM, targetRPM + RPM_STEP);
    }

    public void decreaseRPM() {
        targetRPM = Math.max(100.0, targetRPM - RPM_STEP);

    }

    public double getTargetRPM() {
        return targetRPM;
    }

    public void triggerLaunchSequence() {
        if (Trackables.state == Trackables.ShooterState.DEFAULT && Trackables.robotState == Trackables.RobotTaskState.DEFAULT) {
            Trackables.state = Trackables.ShooterState.REV_UP;
            Trackables.robotState = Trackables.RobotTaskState.SHOOT;
            revTimeoutTimer.reset();
            settleTimer.reset();
            isAtTargetRPM = false;
        }
    }

    public void stopLaunchSequence() {
        Trackables.state = Trackables.ShooterState.DEFAULT;
        if (Trackables.robotState == Trackables.RobotTaskState.SHOOT) {
            Trackables.robotState = Trackables.RobotTaskState.DEFAULT;
        }
        transferRunning = false;
        isAtTargetRPM = false;
        shooterMotor.setPower(0);
        if (transfer != null) {
            transfer.stop();
        }
        gateServo.setPosition(Configuration.SHOOTER_SERVO_CLOSE_POS);
    }

    public Trackables.ShooterState getLauncherState() {
        return Trackables.state;
    }

    public void toggleAutoAim() {
        autoAimEnabled = !autoAimEnabled;
    }

    public boolean isAutoAimEnabled() {
        return autoAimEnabled;
    }

    public void setTurretAngle(double angle) {
        if (turretMotor != null) {
            double minTurretAngle = -140.0;
            double maxTurretAngle = 140.0; // change based on what turret was built too!!!
            currentTurretAngle = Math.max(minTurretAngle, Math.min(maxTurretAngle, angle));
            turretMotor.setTargetPosition((int) (currentTurretAngle * (Constants.TURRET_TICKS_PER_REV / 360.0)) * 80 / 22);
        }
    }


    public void autoAim(Pose currentPose) {
        if (turretMotor == null || !autoAimEnabled) return;
        Pose target = new Pose(0,0);
        switch(Trackables.side){
            case RED:
                target = Constants.redGoalsPoses[currentPose.x() < 72 ? 0 : 1 ];
                break;
            case BLUE:
                target = Constants.blueGoalsPoses[currentPose.x() > 72 ? 0 : 1];

        }
        double turretNewAngle = Math.atan2(target.y()- currentPose.y() , target.x() - currentPose.x());
        turretNewAngle = turretNewAngle / Math.PI * 180;

        setTurretAngle(turretNewAngle);
    }

    public double getCurrentTurretAngle(){
        return currentTurretAngle;
    }

    public int getCurrentTick(){
        return turretMotor.getCurrentPosition();
    }

    public void setAngleZero(){
        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        currentTurretAngle = 1;
    }
}

package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Angle;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.TransferNewish;

@Autonomous
public class RedSidePreloadParkAuto  extends LinearOpMode {
    private static final double TICKS_PER_REV = 384.5;
    private static final double GEAR_RATIO = 1.0;
    private static final double WHEEL_DIAMETER_INCHES = 4.049; // 96mm mecanum wheel
    private static final double COUNTS_PER_INCH = (TICKS_PER_REV * GEAR_RATIO) / (WHEEL_DIAMETER_INCHES * Math.PI);
    private static final double DRIVE_POWER = 0.5;

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    public void move(int forward, int strafe) {
        if (!opModeIsActive()) {
            return;
        }

        int forwardTicks = (int) Math.round(forward * COUNTS_PER_INCH);
        int strafeTicks = (int) Math.round(strafe * COUNTS_PER_INCH);

        int flDelta = forwardTicks + strafeTicks;
        int blDelta = forwardTicks - strafeTicks;
        int frDelta = forwardTicks - strafeTicks;
        int brDelta = forwardTicks + strafeTicks;

        int maxDelta = Math.max(
                Math.max(Math.abs(flDelta), Math.abs(blDelta)),
                Math.max(Math.abs(frDelta), Math.abs(brDelta))
        );
        if (maxDelta == 0) {
            return;
        }

        frontLeft.setTargetPosition(frontLeft.getCurrentPosition() + flDelta);
        backLeft.setTargetPosition(backLeft.getCurrentPosition() + blDelta);
        frontRight.setTargetPosition(frontRight.getCurrentPosition() + frDelta);
        backRight.setTargetPosition(backRight.getCurrentPosition() + brDelta);

        frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        frontLeft.setPower(DRIVE_POWER * Math.abs(flDelta) / maxDelta);
        backLeft.setPower(DRIVE_POWER * Math.abs(blDelta) / maxDelta);
        frontRight.setPower(DRIVE_POWER * Math.abs(frDelta) / maxDelta);
        backRight.setPower(DRIVE_POWER * Math.abs(brDelta) / maxDelta);

        while (opModeIsActive() && (frontLeft.isBusy() || frontRight.isBusy() || backLeft.isBusy() || backRight.isBusy())) {
            telemetry.addData("FL / FR", "%d / %d", frontLeft.getCurrentPosition(), frontRight.getCurrentPosition());
            telemetry.addData("BL / BR", "%d / %d", backLeft.getCurrentPosition(), backRight.getCurrentPosition());
            telemetry.update();
        }

        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    @Override
    public void runOpMode() throws InterruptedException {
        frontLeft = hardwareMap.dcMotor.get("frontLeft");
        frontRight = hardwareMap.dcMotor.get("frontRight");
        backLeft = hardwareMap.dcMotor.get("backLeft");
        backRight = hardwareMap.dcMotor.get("backRight");

        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        frontLeft.setTargetPosition(0);
        frontRight.setTargetPosition(0);
        backLeft.setTargetPosition(0);
        backRight.setTargetPosition(0);

        frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        TransferNewish transfer = new TransferNewish(hardwareMap);
        Intake intake = new Intake(hardwareMap);

        Shooter shooter = new Shooter(hardwareMap, transfer, intake);
        Follower follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(60, 8, 90 * Math.PI/ (180)));
        waitForStart();


        move(25 - 8, 0 );

        follower.update();


//        sleep(200);
//        shooter.triggerLaunchSequence();
//        double thistime = 0;
//        while( thistime < 1000){
//            shooter.updateLauncherState();
//            thistime++;
//        }

        move(110 - 17, 0);

        move(0, -10);





    }
}

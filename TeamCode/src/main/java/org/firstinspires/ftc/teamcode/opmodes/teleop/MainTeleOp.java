package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.controls.DriverControls;
import org.firstinspires.ftc.teamcode.controls.MechanismControls;
import org.firstinspires.ftc.teamcode.field.PoseStorage;

/** The competition TeleOp. Buttons: see DriverControls and MechanismControls. */
@TeleOp(name = "Main TeleOp", group = "Competition")
public class MainTeleOp extends OpMode {
    private Robot robot;
    private DriverControls driver;
    private MechanismControls mechanisms;

    @Override
    public void init() {
        Pose autoEndPose = PoseStorage.autoEndPoseOr(null);
        robot = new Robot(hardwareMap, autoEndPose != null ? autoEndPose : new Pose(0, 0, 0));
        driver = new DriverControls(gamepad1);
        // Pass gamepad2 here to give the mechanisms to a second driver.
        mechanisms = new MechanismControls(gamepad1);

        telemetry.addData("Start pose", autoEndPose != null ? "from autonomous"
                : "(0, 0, 0): no recent auto, so aim mode's bucket is relative to where the robot is now");
    }

    @Override
    public void loop() {
        driver.update(robot.drive);
        mechanisms.update(robot.intake, robot.transfer, robot.shooter);
        robot.periodic();
        robot.addTelemetry(telemetry);
    }

    @Override
    public void stop() {
        if (robot != null) robot.stop();
    }
}

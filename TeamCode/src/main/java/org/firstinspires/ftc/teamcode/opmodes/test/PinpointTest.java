package org.firstinspires.ftc.teamcode.opmodes.test;

import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Shows the Pinpoint's position using the same settings (pod offsets, directions, pod type) as
 * the Pedro follower, from Constants.localizerConfig, so this test checks what the robot drives
 * with. Push the robot around and compare against a tape measure.
 */
@TeleOp(name = "Pinpoint Test Code", group = "Test")
public class PinpointTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        PinpointLocalizer localizer = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);
        localizer.setPose(new Pose(0, 0, 0));
        // Same device the localizer uses, only to read its status.
        GoBildaPinpointDriver pinpoint =
                hardwareMap.get(GoBildaPinpointDriver.class, Constants.localizerConfig.name.get());

        telemetry.addLine("Pinpoint Initialized (Pedro localizer settings). Press Start.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Must call update() once per loop to refresh position and velocity data
            localizer.update();

            Pose pose = localizer.pose();
            telemetry.addData("X Position (in)", "%.2f", pose.x());
            telemetry.addData("Y Position (in)", "%.2f", pose.y());
            telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
            telemetry.addData("Status", pinpoint.getDeviceStatus());
            telemetry.update();
        }
    }
}

package org.firstinspires.ftc.teamcode.opmodes.auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.field.PoseStorage;

/** Drives a square, with Ivy commands. */
@Autonomous(name = "AutoPath", group = "Test")
public class AutoPath extends LinearOpMode {
    private static final PoseFactory POSES = PoseFactory.degrees();
    private static final Pose START = POSES.of(15, 15, 90);
    private static final Pose CORNER_1 = POSES.of(15, 50, 0);
    private static final Pose CORNER_2 = POSES.of(50, 50, -90);
    private static final Pose CORNER_3 = POSES.of(50, 15, 180);
    private static final Pose CORNER_4 = POSES.of(15, 15, 90);

    private Follower follower;

    public Command autoRoutine() {
        return sequential(
                follow(follower, line(START, CORNER_1)),
                follow(follower, line(CORNER_1, CORNER_2)),
                follow(follower, line(CORNER_2, CORNER_3)),
                follow(follower, line(CORNER_3, CORNER_4))
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        Robot robot = new Robot(hardwareMap, START);
        follower = robot.follower;
        try {
            waitForStart();
            schedule(autoRoutine());

            while (opModeIsActive()) {
                robot.periodic();
                Scheduler.execute();

                if (follower.currentPath() != null) {
                    telemetry.addData("Path", "%d, %.1f in to go",
                            follower.pathIndex(), follower.distanceToEndpoint());
                }
                robot.addTelemetry(telemetry);
                telemetry.update();
            }
        } finally {
            PoseStorage.saveAutoEndPose(follower.pose());  // TeleOp starts from here
            robot.stop();
        }
    }

    private static Path line(Pose start, Pose end) {
        return Paths.line(start, end).linear(start, end);
    }
}

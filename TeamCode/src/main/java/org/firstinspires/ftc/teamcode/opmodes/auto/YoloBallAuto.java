package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.field.PoseStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.BallVision;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.vision.yolo.YoloDetection;

import java.util.List;

/**
 * Drives a line; if the camera sees a ball on the way, turns to it, drives over it with the intake
 * on, then returns to the end of the line.
 */
@Autonomous(name = "YOLO Ball Interrupt Auto", group = "Competition")
public class YoloBallAuto extends LinearOpMode {

    public enum AutoState {
        SEARCH_LINE,
        TURN_TO_BALL,
        DRIVE_TO_BALL,
        RETURN_TO_END,
        DONE
    }

    // Every state that waits on the robot has a timeout, so the auto can never hang.
    private static final double TURN_TIMEOUT_S = 1.5;
    private static final double DRIVE_TIMEOUT_S = 2.5;
    private static final double RETURN_TIMEOUT_S = 5.0;
    private static final double TURN_TOLERANCE_RAD = Math.toRadians(2.5);
    private static final double MAX_CHASE_DISTANCE = 30.0;  // inches
    private static final double PATH_SPEED = 0.2;  // fraction of full speed
    /**
     * Without an intake sensor: the ball counts as collected once YOLO has not seen any ball for
     * this long. A single missed frame is not enough.
     */
    private static final double BALL_LOST_S = 0.4;

    private static final Pose START_POSE = new Pose(0, 0, 0);
    private static final Pose LINE_END_POSE = new Pose(36, 0, 0);

    private Robot robot;
    private Follower follower;
    private BallVision vision;
    private AutoState currentState = AutoState.SEARCH_LINE;
    private double targetBallHeading = 0;
    private final ElapsedTime stateTimer = new ElapsedTime();
    private final ElapsedTime ballLostTimer = new ElapsedTime();
    /** This loop's detections. */
    private List<YoloDetection> detections;

    @Override
    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap, START_POSE);
        follower = robot.follower;

        try {
            vision = robot.register(new BallVision(hardwareMap));

            telemetry.addData("Ball sensor", robot.intake.hasBallSensor() ? "found"
                    : "none (\"" + HardwareNames.INTAKE_SENSOR + "\"): using the camera instead");
            telemetry.update();

            waitForStart();
            follower.follow(line(START_POSE, LINE_END_POSE));
            setState(AutoState.SEARCH_LINE);

            while (opModeIsActive()) {
                robot.periodic();
                detections = vision.detections();
                updateStateMachine();

                telemetry.addData("State", "%s (%.1f s)", currentState, stateTimer.seconds());
                robot.addTelemetry(telemetry);
                telemetry.update();
            }
        } finally {
            // Runs when the match ends too: TeleOp starts from this pose, and the camera and the
            // model's native memory are released.
            PoseStorage.saveAutoEndPose(follower.pose());
            robot.stop();
        }
    }

    private void updateStateMachine() {
        switch (currentState) {
            case SEARCH_LINE:
                if (!detections.isEmpty()) {
                    Pose currentPose = follower.pose();

                    // horizontalAngleDeg is in degrees and positive when the ball is RIGHT of
                    // centre. Pedro headings are radians, counter-clockwise positive, so a ball on
                    // the right means turning clockwise: subtract. (Assumes a forward-facing,
                    // upright camera.)
                    double angleToBallRad = Math.toRadians(detections.get(0).horizontalAngleDeg);
                    targetBallHeading = normalizeRadians(currentPose.heading() - angleToBallRad);

                    // Stop following the line and hold position while turning to the ball
                    follower.hold(new Pose(currentPose.x(), currentPose.y(), targetBallHeading));
                    setState(AutoState.TURN_TO_BALL);
                } else if (!follower.isBusy()) {
                    setState(AutoState.DONE);  // no ball by the end of the line
                }
                break;

            case TURN_TO_BALL:
                // On timeout, chase anyway: the chase path keeps correcting the heading.
                double headingError = Math.abs(normalizeRadians(targetBallHeading - follower.pose().heading()));
                if (headingError < TURN_TOLERANCE_RAD || stateTimer.seconds() > TURN_TIMEOUT_S) {
                    Pose current = follower.pose();
                    Pose chaseEnd = new Pose(
                            current.x() + MAX_CHASE_DISTANCE * Math.cos(targetBallHeading),
                            current.y() + MAX_CHASE_DISTANCE * Math.sin(targetBallHeading),
                            targetBallHeading
                    );
                    follower.follow(Paths.line(current, chaseEnd).constant(targetBallHeading)
                            .with(Constants.foresightConfig.maxPathSpeed.at(PATH_SPEED)));
                    robot.intake.setState(Intake.State.IN);
                    ballLostTimer.reset();
                    setState(AutoState.DRIVE_TO_BALL);
                }
                break;

            case DRIVE_TO_BALL:
                if (!detections.isEmpty()) ballLostTimer.reset();
                if (intakeHasBall() || !follower.isBusy() || stateTimer.seconds() > DRIVE_TIMEOUT_S) {
                    robot.intake.setState(Intake.State.OFF);
                    follower.follow(line(follower.pose(), LINE_END_POSE));
                    setState(AutoState.RETURN_TO_END);
                }
                break;

            case RETURN_TO_END:
                if (!follower.isBusy()) {
                    setState(AutoState.DONE);
                } else if (stateTimer.seconds() > RETURN_TIMEOUT_S) {
                    follower.hold(follower.pose());  // stuck: stop pushing
                    setState(AutoState.DONE);
                }
                break;

            case DONE:
                break;
        }
    }

    private void setState(AutoState newState) {
        currentState = newState;
        stateTimer.reset();
        if (newState == AutoState.DONE) vision.stop();  // free the CPU and the camera
    }

    private boolean intakeHasBall() {
        if (robot.intake.hasBallSensor()) return robot.intake.ballInIntake();
        return ballLostTimer.seconds() > BALL_LOST_S;
    }

    /** A straight, slow path whose heading turns evenly from start's to end's. */
    private static Path line(Pose start, Pose end) {
        return Paths.line(start, end).linear(start, end)
                .with(Constants.foresightConfig.maxPathSpeed.at(PATH_SPEED));
    }

    private static double normalizeRadians(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }
}

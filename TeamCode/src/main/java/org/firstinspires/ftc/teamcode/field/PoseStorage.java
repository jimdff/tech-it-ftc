package org.firstinspires.ftc.teamcode.field;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

/**
 * Passes the robot's pose from the end of autonomous to TeleOp, through the SDK's blackboard
 * (it lives as long as the Robot Controller app is running).
 */
public final class PoseStorage {
    private static final String POSE_KEY = "teamcode.autoEndPose";
    private static final String TIME_KEY = "teamcode.autoEndTimeMs";

    /** An auto pose older than this is from an earlier practice run, not this match: ignore it. */
    private static final long MAX_AGE_MS = 2 * 60 * 1000;

    private PoseStorage() { }

    /** Call when an autonomous ends, with the follower's last pose. */
    public static void saveAutoEndPose(Pose pose) {
        OpMode.blackboard.put(POSE_KEY, pose);
        OpMode.blackboard.put(TIME_KEY, System.currentTimeMillis());
    }

    /**
     * The pose the last autonomous ended at, if it ended less than 2 minutes ago; otherwise
     * {@code fallback}. Re-initializing TeleOp in that window gets the same pose again.
     */
    public static Pose autoEndPoseOr(Pose fallback) {
        Object pose = OpMode.blackboard.get(POSE_KEY);
        Object time = OpMode.blackboard.get(TIME_KEY);
        if (pose instanceof Pose && time instanceof Long
                && System.currentTimeMillis() - (Long) time < MAX_AGE_MS) {
            return (Pose) pose;
        }
        return fallback;
    }
}

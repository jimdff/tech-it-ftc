package org.firstinspires.ftc.teamcode.field;

import com.pedropathing.math.Pose;

/**
 * Field positions, in inches, in the same coordinates as the autonomous start pose: TeleOp
 * inherits the pose autonomous ended at (see PoseStorage).
 */
public final class FieldPoses {
    private FieldPoses() { }

    /** Aim mode turns the robot to face this point. */
    public static final Pose BUCKET = new Pose(20, 20);
}

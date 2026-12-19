package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Non-final fields can be changed live from FTC Dashboard. */
@Config
public class ShooterConfig {
    // REVERSE with positive speed spins the flywheel the same way FORWARD with negated power did.
    public static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.REVERSE;

    /** Flywheel speed at the start of an OpMode, as a fraction (0..1) of the motor's top speed. */
    public static double START_SPEED = 0.5;
    /** How much one D-pad press changes the speed. */
    public static double SPEED_STEP = 0.05;

    /**
     * true: the hub holds the flywheel at a set velocity using the motor's encoder, so shots stay
     * the same as the battery drains. Needs the encoder cable plugged into outm's encoder port:
     * without it the hub reads 0 and drives the motor at full power.
     * false: plain power.
     */
    public static boolean USE_VELOCITY_CONTROL = true;

    /** atSpeed() is true when the flywheel is within this fraction of its target velocity. */
    public static double AT_SPEED_TOLERANCE = 0.05;
}

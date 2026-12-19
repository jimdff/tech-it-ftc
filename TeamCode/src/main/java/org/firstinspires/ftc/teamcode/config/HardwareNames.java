package org.firstinspires.ftc.teamcode.config;

/**
 * Device names in the Robot Controller's active configuration. A name changes here and nowhere
 * else.
 */
public final class HardwareNames {
    private HardwareNames() { }

    // Drivetrain and odometry (used by pedro/Constants)
    public static final String FRONT_LEFT_DRIVE = "fld";
    public static final String FRONT_RIGHT_DRIVE = "frd";
    public static final String BACK_LEFT_DRIVE = "bld";
    public static final String BACK_RIGHT_DRIVE = "brd";
    public static final String PINPOINT = "pinpoint";

    // Mechanisms
    public static final String INTAKE_MOTOR = "intm";
    public static final String TRANSFER_MOTOR = "trsm";
    public static final String SHOOTER_MOTOR = "outm";

    /**
     * Optional: a distance sensor (REV Color Sensor V3 or 2m Distance Sensor) that sees a ball
     * inside the intake. Used when the robot configuration has it.
     */
    public static final String INTAKE_SENSOR = "intakeSensor";

    public static final String WEBCAM = "Webcam 1";
}

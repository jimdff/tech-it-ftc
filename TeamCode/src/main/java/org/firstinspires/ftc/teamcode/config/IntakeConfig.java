package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Non-final fields can be changed live from FTC Dashboard. */
@Config
public class IntakeConfig {
    public static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static double POWER = 1.0;
    /** With an intake sensor: a ball closer than this is in the intake. */
    public static double BALL_DISTANCE_CM = 5.0;
}

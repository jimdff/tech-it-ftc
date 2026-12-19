package org.firstinspires.ftc.teamcode.subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * One mechanism. Its methods (setState, toggle, ...) only record what it should do; periodic()
 * is the one place that talks to the hardware. Robot calls periodic() once per loop, so every
 * OpMode runs the mechanisms the same way.
 */
public interface Subsystem {
    /** Read sensors and write outputs. Called once per loop by {@code Robot.periodic()}. */
    void periodic();

    void addTelemetry(Telemetry telemetry);

    /** Stop every actuator now. Called when the OpMode ends. */
    void stop();
}

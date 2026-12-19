package org.firstinspires.ftc.teamcode.controls;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.subsystems.Drive;

/**
 * Driving buttons.
 *
 * <pre>
 *   Sticks        drive, field-centric
 *   Y             aim at the bucket on/off
 *   B             hold position when the sticks are released, on/off
 *   Back / Share  make the robot's current facing "forward" for the sticks
 * </pre>
 */
public class DriverControls {
    private final Gamepad gamepad;

    public DriverControls(Gamepad gamepad) {
        this.gamepad = gamepad;
    }

    /** Call once per loop, before {@code Robot.periodic()}. */
    public void update(Drive drive) {
        if (gamepad.yWasPressed()) drive.toggleMode(Drive.Mode.AIM);
        if (gamepad.bWasPressed()) drive.toggleMode(Drive.Mode.HOLD);
        if (gamepad.backWasPressed()) drive.resetForward();

        drive.driveFieldCentric(-gamepad.left_stick_y, -gamepad.left_stick_x, -gamepad.right_stick_x);
    }
}

package org.firstinspires.ftc.teamcode.controls;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;

/**
 * Intake, transfer and shooter buttons. Each press toggles once, however long it is held.
 *
 * <pre>
 *   Left bumper    intake collect on/off
 *   Right bumper   intake reverse on/off
 *   X              transfer on/off
 *   A              shooter on/off
 *   D-pad up/down  shooter speed +/- ShooterConfig.SPEED_STEP
 * </pre>
 */
public class MechanismControls {
    private final Gamepad gamepad;

    public MechanismControls(Gamepad gamepad) {
        this.gamepad = gamepad;
    }

    /** Call once per loop, before {@code Robot.periodic()}. */
    public void update(Intake intake, Transfer transfer, Shooter shooter) {
        if (gamepad.leftBumperWasPressed()) intake.toggle(Intake.State.IN);
        if (gamepad.rightBumperWasPressed()) intake.toggle(Intake.State.OUT);
        if (gamepad.xWasPressed()) transfer.toggle(Transfer.State.FEED);
        if (gamepad.aWasPressed()) shooter.toggle();
        if (gamepad.dpadUpWasPressed()) shooter.changeSpeed(ShooterConfig.SPEED_STEP);
        if (gamepad.dpadDownWasPressed()) shooter.changeSpeed(-ShooterConfig.SPEED_STEP);
    }
}

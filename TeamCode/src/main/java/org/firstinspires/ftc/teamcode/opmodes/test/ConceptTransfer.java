package org.firstinspires.ftc.teamcode.opmodes.test;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.controls.MechanismControls;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;

import java.util.Arrays;
import java.util.List;

/**
 * Intake, transfer and shooter with Main TeleOp's buttons, no driving. Needs no drive motors or
 * Pinpoint, so it runs on a bench.
 */
@TeleOp(name = "ConceptTransfer", group = "Test")
public class ConceptTransfer extends OpMode {
    private Intake intake;
    private Transfer transfer;
    private Shooter shooter;
    private List<Subsystem> subsystems;
    private MechanismControls controls;

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap);
        subsystems = Arrays.asList(intake, transfer, shooter);
        controls = new MechanismControls(gamepad1);
        telemetry.addLine("LB/RB: intake   X: transfer   A: shooter   D-pad: shooter speed");
    }

    @Override
    public void loop() {
        controls.update(intake, transfer, shooter);
        for (Subsystem subsystem : subsystems) {
            subsystem.periodic();
            subsystem.addTelemetry(telemetry);
        }
    }

    @Override
    public void stop() {
        if (subsystems == null) return;
        for (Subsystem subsystem : subsystems) subsystem.stop();
    }
}

package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.TransferConfig;

/** Moves balls from the intake to the shooter. */
public class Transfer implements Subsystem {
    public enum State {
        OFF(0), FEED(1), REVERSE(-1);

        final int sign;

        State(int sign) {
            this.sign = sign;
        }
    }

    private final DcMotor motor;
    private State state = State.OFF;

    public Transfer(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, HardwareNames.TRANSFER_MOTOR);
        motor.setDirection(TransferConfig.DIRECTION);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setPower(0);
    }

    public void setState(State state) {
        this.state = state;
    }

    /** Switches to {@code target}, or OFF if already there. */
    public void toggle(State target) {
        state = state == target ? State.OFF : target;
    }

    public State getState() {
        return state;
    }

    @Override
    public void periodic() {
        motor.setPower(state.sign * TransferConfig.POWER);
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Transfer", state);
    }

    @Override
    public void stop() {
        state = State.OFF;
        motor.setPower(0);
    }
}

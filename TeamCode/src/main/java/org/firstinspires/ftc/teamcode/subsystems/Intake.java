package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.IntakeConfig;

/** Front roller that collects balls, with an optional sensor that sees a ball inside it. */
public class Intake implements Subsystem {
    public enum State {
        OFF(0), IN(1), OUT(-1);

        final int sign;

        State(int sign) {
            this.sign = sign;
        }
    }

    private final DcMotor motor;
    /** null when the robot configuration has no intake sensor. */
    private final DistanceSensor ballSensor;
    private State state = State.OFF;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, HardwareNames.INTAKE_MOTOR);
        motor.setDirection(IntakeConfig.DIRECTION);
        motor.setPower(0);
        ballSensor = hardwareMap.tryGet(DistanceSensor.class, HardwareNames.INTAKE_SENSOR);
    }

    public void setState(State state) {
        this.state = state;
    }

    /** Switches to {@code target}, or OFF if already there: one button turns a direction on and off. */
    public void toggle(State target) {
        state = state == target ? State.OFF : target;
    }

    public State getState() {
        return state;
    }

    public boolean hasBallSensor() {
        return ballSensor != null;
    }

    /** True when the intake sensor sees a ball. Reads the sensor (an I2C read); false without one. */
    public boolean ballInIntake() {
        return ballSensor != null
                && ballSensor.getDistance(DistanceUnit.CM) < IntakeConfig.BALL_DISTANCE_CM;
    }

    @Override
    public void periodic() {
        motor.setPower(state.sign * IntakeConfig.POWER);  // the SDK skips repeats of the same power
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Intake", state);
    }

    @Override
    public void stop() {
        state = State.OFF;
        motor.setPower(0);
    }
}

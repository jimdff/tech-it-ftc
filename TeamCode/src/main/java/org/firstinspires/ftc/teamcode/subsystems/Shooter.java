package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;

/**
 * The flywheel.
 *
 * <p>With {@link ShooterConfig#USE_VELOCITY_CONTROL} on, the speed is a fraction of the motor's
 * top speed and the hub holds that velocity with the encoder, so shots don't get shorter as the
 * battery drains.
 */
public class Shooter implements Subsystem {
    public enum State { OFF, SPINNING }

    private final DcMotorEx motor;
    /** Top speed of the motor type chosen in the robot configuration, in encoder ticks per second. */
    private final double maxTicksPerSecond;
    private State state = State.OFF;
    private double speed = ShooterConfig.START_SPEED;
    private double measuredVelocity;
    /** The velocity last sent to the hub, or NaN while in plain power mode. */
    private double commandedVelocity = Double.NaN;

    public Shooter(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, HardwareNames.SHOOTER_MOTOR);
        motor.setDirection(ShooterConfig.DIRECTION);
        // Let the flywheel coast down: braking it puts its stored energy into the gearbox.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        maxTicksPerSecond = motor.getMotorType().getAchieveableMaxTicksPerSecond();
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setPower(0);
    }

    public void spinUp() {
        state = State.SPINNING;
    }

    public void setState(State state) {
        this.state = state;
    }

    /** Spin up if off, off if spinning. */
    public void toggle() {
        state = state == State.SPINNING ? State.OFF : State.SPINNING;
    }

    public State getState() {
        return state;
    }

    /** Speed as a fraction (0..1) of the motor's top speed; applies while spinning too. */
    public void setSpeed(double speed) {
        this.speed = Range.clip(speed, 0.0, 1.0);
    }

    public void changeSpeed(double delta) {
        setSpeed(speed + delta);
    }

    public double getSpeed() {
        return speed;
    }

    /** Target flywheel velocity in encoder ticks per second (0 when off). */
    public double getTargetVelocity() {
        return state == State.SPINNING ? speed * maxTicksPerSecond : 0;
    }

    /** Flywheel velocity in encoder ticks per second, as read in the last periodic(). */
    public double getVelocity() {
        return measuredVelocity;
    }

    /** True once the flywheel is within tolerance of its target: safe to feed a ball. */
    public boolean atSpeed() {
        if (state != State.SPINNING) return false;
        if (!ShooterConfig.USE_VELOCITY_CONTROL) return true;  // nothing to compare against
        double target = getTargetVelocity();
        return Math.abs(measuredVelocity - target) <= ShooterConfig.AT_SPEED_TOLERANCE * target;
    }

    @Override
    public void periodic() {
        measuredVelocity = motor.getVelocity();
        if (state == State.SPINNING && ShooterConfig.USE_VELOCITY_CONTROL) {
            double target = getTargetVelocity();
            // Unlike setPower, the SDK sends every setVelocity call to the hub: only send changes.
            if (target != commandedVelocity) {
                motor.setVelocity(target);  // switches the motor to RUN_USING_ENCODER
                commandedVelocity = target;
            }
        } else {
            if (!Double.isNaN(commandedVelocity)) {
                // In RUN_USING_ENCODER, power 0 means "hold 0 ticks/s", which brakes the flywheel
                // hard. Plain power mode lets it coast instead.
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                commandedVelocity = Double.NaN;
            }
            motor.setPower(state == State.SPINNING ? speed : 0);
        }
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Shooter", "%s  speed %.2f", state, speed);
        if (ShooterConfig.USE_VELOCITY_CONTROL) {
            telemetry.addData("Shooter ticks/s", "%.0f / %.0f%s", measuredVelocity,
                    getTargetVelocity(), atSpeed() ? "  READY" : "");
        }
    }

    @Override
    public void stop() {
        state = State.OFF;
        periodic();
    }
}

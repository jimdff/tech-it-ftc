package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.HardwareNames;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set(HardwareNames.FRONT_LEFT_DRIVE);
        c.frontRightName.set(HardwareNames.FRONT_RIGHT_DRIVE);
        c.backLeftName.set(HardwareNames.BACK_LEFT_DRIVE);
        c.backRightName.set(HardwareNames.BACK_RIGHT_DRIVE);
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set(HardwareNames.PINPOINT);
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(3.390289366714598);
        c.yPodOffset.set(1.3411694624292572);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.24090802483043924);
                Controller secondaryTranslationalForward = Controller.proportional(0.08900907799386859);
                Controller primaryTranslationalLateral = Controller.proportional(0.41691623873250894);
                Controller secondaryTranslationalLateral = Controller.proportional(0.154039410004591);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.016067720954348993));
                c.brake.set(Controller.proportionalFeedforward(0.013657562811196643));

                c.headingFeedback.set(Controller.proportional(3.5499182752383356));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.03510166043630082, 0.014373424643298006));

                c.linearBrakeCoefficients.set(Matrix.diag(0.05162855019435052, 0.08677246153260439));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0037699218715917236, 0.0026942332462243372));

                c.maxAchievableForwardVelocity.set(62.873820167236644);
                c.maxAchievableStrafeVelocity.set(55.85276307830941);
                c.naturalForwardDeceleration.set(30.079621819109956);
                c.naturalStrafeDeceleration.set(38.96669550033134);

                c.maxPathSpeed.set(1.0);
            }
    );
}
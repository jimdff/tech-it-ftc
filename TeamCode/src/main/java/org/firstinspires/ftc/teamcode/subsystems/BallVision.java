package org.firstinspires.ftc.teamcode.subsystems;

import android.util.Size;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.config.HardwareNames;
import org.firstinspires.ftc.teamcode.config.VisionConfig;
import org.firstinspires.ftc.teamcode.vision.yolo.Yolo26Processor;
import org.firstinspires.ftc.teamcode.vision.yolo.YoloDetection;
import org.firstinspires.ftc.vision.VisionPortal;

import java.util.Collections;
import java.util.List;

/** The webcam running the YOLO ball model. Not part of Robot: an OpMode that needs it registers it. */
public class BallVision implements Subsystem {
    private final Yolo26Processor yolo;
    private final VisionPortal portal;
    private final boolean streaming;
    private List<YoloDetection> detections = Collections.emptyList();
    private boolean closed = false;

    public BallVision(HardwareMap hardwareMap) {
        yolo = new Yolo26Processor.Builder()
                .setModel(VisionConfig.MODEL)
                .setNumThreads(VisionConfig.THREADS)
                .setMinConfidence((float) VisionConfig.MIN_CONFIDENCE)
                .build();
        try {
            portal = new VisionPortal.Builder()
                    .setCamera(hardwareMap.get(WebcamName.class, HardwareNames.WEBCAM))
                    .setCameraResolution(new Size(VisionConfig.CAMERA_WIDTH, VisionConfig.CAMERA_HEIGHT))
                    .addProcessor(yolo)
                    .build();
        } catch (RuntimeException e) {
            yolo.close();  // the model holds native memory
            throw e;
        }
        FtcDashboard dashboard = FtcDashboard.getInstance();
        streaming = dashboard != null && VisionConfig.DASHBOARD_STREAM_FPS > 0;
        if (streaming) dashboard.startCameraStream(portal, VisionConfig.DASHBOARD_STREAM_FPS);
    }

    /**
     * This loop's detections, best first. The camera thread replaces the model's list at any
     * time, so periodic() takes one copy per loop and everything in that loop sees the same balls.
     */
    public List<YoloDetection> detections() {
        return detections;
    }

    @Override
    public void periodic() {
        detections = closed ? Collections.<YoloDetection>emptyList() : yolo.getDetections();
    }

    @Override
    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Balls seen", closed ? "camera off" : String.valueOf(detections.size()));
    }

    /** Closes the camera stream, the camera and the model, once. */
    @Override
    public void stop() {
        if (closed) return;
        closed = true;
        detections = Collections.emptyList();
        if (streaming) FtcDashboard.getInstance().stopCameraStream();
        portal.close();
        yolo.close();  // after the portal, so no frame is still using the model
    }
}

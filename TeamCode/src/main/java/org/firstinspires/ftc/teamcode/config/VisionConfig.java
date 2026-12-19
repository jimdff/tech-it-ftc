package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;

/** Read when the camera starts, so a change from FTC Dashboard applies at the next INIT. */
@Config
public class VisionConfig {
    /** Model file under TeamCode/src/main/assets. */
    public static String MODEL = "yolo/balls26half_192x160_int8.tflite";
    public static int THREADS = 4;
    public static double MIN_CONFIDENCE = 0.20;
    public static int CAMERA_WIDTH = 640;
    public static int CAMERA_HEIGHT = 480;
    /** Camera stream to FTC Dashboard, frames per second. 0 turns it off. */
    public static int DASHBOARD_STREAM_FPS = 5;
}

# TeamCode

## Layout

```
teamcode/
  Robot.java        builds every subsystem; one periodic() call per loop runs them all
  subsystems/       one class per mechanism: Drive, Intake, Transfer, Shooter, BallVision
  controls/         gamepad -> subsystem commands: DriverControls, MechanismControls
  config/           tunable numbers (live in FTC Dashboard) and HardwareNames
  field/            field positions (FieldPoses) and the auto -> TeleOp pose hand-off (PoseStorage)
  opmodes/
    teleop/         MainTeleOp
    auto/           YoloBallAuto, AutoPath
    test/           bench and sensor tests
  pedro/            Pedro Pathing constants and tuning OpModes
  vision/yolo/      YOLO model runner (VisionProcessor)
```

## Rules

- A subsystem's methods (`setState`, `toggle`, ...) only record what it should do.
  `periodic()` is the one place that reads and writes its hardware.
- An OpMode builds a `Robot` in init, tells the subsystems what to do, then calls
  `robot.periodic()` once per loop. Never `sleep()` in a loop.
- Device names live in `config/HardwareNames` only. Numbers to tune live in `config/`.
- Every autonomous saves its last pose with `PoseStorage.saveAutoEndPose` in a `finally`
  block, so TeleOp starts where auto ended.

## Adding a mechanism

1. `config/HardwareNames`: add its device names. `config/<Name>Config`: its tunable numbers.
2. `subsystems/<Name>.java`: `implements Subsystem`, takes `HardwareMap` in its constructor.
3. `Robot`: add a `public final` field and `register(new <Name>(hardwareMap))`.
4. `controls/`: map its buttons.

## Main TeleOp controls (gamepad1)

| Button          | Action                                                |
|-----------------|-------------------------------------------------------|
| Sticks          | drive, field-centric                                  |
| Y               | aim at the bucket on/off                              |
| B               | hold position when the sticks are released, on/off    |
| Back / Share    | make the robot's current facing "forward"             |
| Left bumper     | intake collect on/off                                 |
| Right bumper    | intake reverse on/off                                 |
| X               | transfer on/off                                       |
| A               | shooter on/off                                        |
| D-pad up/down   | shooter speed +/- 0.05                                |

To give the mechanisms to a second driver, pass `gamepad2` to `MechanismControls` in
`MainTeleOp`.

## Robot configuration names

| Name           | Device                                          |
|----------------|-------------------------------------------------|
| `fld` `frd` `bld` `brd` | drive motors (front/back, left/right)  |
| `pinpoint`     | goBILDA Pinpoint odometry computer              |
| `intm`         | intake motor                                    |
| `trsm`         | transfer motor                                  |
| `outm`         | shooter motor, with its encoder cable plugged in |
| `intakeSensor` | optional distance sensor that sees a ball in the intake |
| `Webcam 1`     | webcam for YOLO                                 |

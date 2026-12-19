# Change report: battery protection

| | |
|---|---|
| Commit | `81c1504`: Add battery protection: drive ramp, low-power mode, jam cutoff, voltage log |
| Merged | 2026-12-19 into `master` by [jimdff/tech-it-ftc#3](https://github.com/jimdff/tech-it-ftc/pull/3) (merge commit `bf8e5e8`) |
| Size | 9 files, +327 / −27 lines |
| Status | Compiles. Scratch test harness passes. **Not yet run on the robot.** |

## Why

The robot was losing performance during matches in four ways:

1. The hubs rebooted and the Driver Station lost the robot (brownout).
2. Shots got shorter as the match went on.
3. Driving felt weak, especially with the shooter or intake running.
4. Motors and hubs got hot.

The robot plays each match on one REV 12 V NiMH battery (3000 mAh). The 7 motors can ask for far
more current than that battery can deliver without its voltage sagging:

| Motor | Count | Stall current each |
|---|---|---|
| goBILDA Yellow Jacket 312 RPM (drive) | 4 | 9.2 A |
| REV HD Hex (intake, transfer, shooter) | 3 | 8.5 A |

Battery voltage under load:

```
V = (V_oc + R·(C − I_e)) / (1 + R·A)
    A = Σ u² · I_stall / 12      (u = motor power, −1..1)
    C = Σ u · s · I_stall        (s = motor speed as a fraction of top speed)
    I_e ≈ 0.6 A                  (hubs, webcam, Pinpoint)
    V_oc ≈ 13 V (charged), R ≈ 0.12 Ω (battery + wiring; an estimate, to be measured)
```

| Moment | Current | Voltage |
|---|---|---|
| 4 drive motors, full power from a standstill | ~30 A | ~9.5 V |
| All 7 motors at full power from a standstill | ~42 A | ~8.0 V |
| Full speed forward, then full reverse | ~56 A | ~6.2 V, likely a reboot |
| Cruising at full speed | ~5 A | ~12.4 V |

The worst moments are the drivetrain starting or reversing all at once, and a jammed mechanism
sitting near stall current. The webcam and Pinpoint draw very little power and are not the cause.

## What changed

### 1. Drive ramp (`subsystems/Drive.java`, `config/DriveConfig.java`)

- **What:**
  - TeleOp stick input may grow by at most `ACCEL_LIMIT` per second (4.0, so 0 to full in 0.25 s).
  - Slowing down is never limited.
  - A reversal drops to 0 first, then ramps up again.
- **Why:** it turns the 56 A "full forward to full reverse" spike into roughly 20 A, and stops the four drive motors from all starting at full power together.
- **Also:**
  - `driveFieldCentric()` now only records the stick input; `periodic()` applies it, which matches the project's Subsystem rule.
  - A pause between loops allows at most 0.1 s of ramp, so the robot never jumps.
  - Autonomous paths are not ramped.

### 2. Low-power mode (`subsystems/PowerMonitor.java`, `Robot.java`)

- **What:**
  - Reads the battery voltage every 50 ms.
  - Below `LOW_VOLTAGE` (9 V), TeleOp driving is scaled ×0.6 and the intake ×0.5.
  - Normal power returns once the voltage is above `RECOVER_VOLTAGE` (10 V) and no reading has been below 9 V for `LOW_POWER_MIN_S` (1 s).
- **Why:** cutting the load as the voltage sags keeps it from falling far enough to reboot the hubs. Losing some speed for a moment is better than losing the robot.
- **Not scaled:** autonomous paths and the shooter, so scoring stays consistent.
- **Cost:** each voltage read is a separate hub transaction (~2 ms), so it reads at 20 Hz, not every loop.

### 3. Jam cutoff (`subsystems/StallDetector.java`, `Intake.java`, `Transfer.java`)

- **What:**
  - An intake or transfer motor drawing more than `STALL_AMPS` (6 A) for `STALL_TIME_S` (0.5 s) switches itself off.
  - Telemetry shows `JAMMED` until its button is pressed again.
  - Short spikes when a motor starts don't count.
- **Why:** a jammed roller pulls near-stall current (8.5 A) until someone notices. That heats the motor and drains the battery for nothing.
- **Cost:**
  - Current is read every 100 ms, and only while the motor runs.
  - `Intake` and `Transfer` now use `DcMotorEx` to read current; no wiring change is needed.

### 4. Voltage log (`PowerMonitor`, telemetry, robot log)

- **What:**
  - Telemetry shows `Battery 12.6 V (lowest 9.8)` and `LOW-POWER MODE` while it is on.
  - The robot log (tag `Power`) records each new low (every 0.25 V), every low-power switch, and every jam.
- **Why:** after a disconnect, the log shows whether the voltage dropped first (battery) or not (static or a loose connector). The lowest voltage is also what the thresholds are tuned from.

### 5. Configuration and docs

- `config/PowerConfig.java` (new): every threshold above, live-tunable in FTC Dashboard.
- `teamcode/readme.md`: new "Power protection" section.

## Files

| File | Change |
|---|---|
| `Robot.java` | Builds `PowerMonitor`; each loop reads the battery and sets the drive and intake power scales before the subsystems run |
| `config/DriveConfig.java` | `ACCEL_LIMIT` |
| `config/PowerConfig.java` | New: voltage, scale and stall thresholds |
| `subsystems/Drive.java` | Stick input applied in `periodic()`, with ramp and power scale |
| `subsystems/Intake.java` | Jam cutoff, power scale, current in telemetry |
| `subsystems/Transfer.java` | Jam cutoff, current in telemetry |
| `subsystems/PowerMonitor.java` | New: battery voltage, low-power mode, logging |
| `subsystems/StallDetector.java` | New: high-current timer shared by intake and transfer |
| `readme.md` | "Power protection" section |

## What drivers will notice

- Driving builds up over a quarter of a second instead of jumping to full power. Stopping is unchanged.
- On a sagging battery, driving and the intake briefly get weaker and telemetry shows `LOW-POWER MODE`.
- A jammed intake or transfer stops by itself. Clear the jam and press its button again.

## How it was checked

- Compiled against FTC SDK 12.0.0 and Pedro Pathing 3.0.2, with no new warnings.
- Scratch test harness with fake motors, a fake battery and a real Pedro follower: 26 power checks, run 5 times. The earlier 39 subsystem and 17 autonomous checks still pass.
- Checked: ramp timing, instant stop, reversal from 0, low-power entry, minimum hold and recovery, power scales, logging, stall after 0.5 s, start-up spike ignored, read rates.
- **Not checked:** anything on the real robot. The thresholds (9 V, 10 V, 6 A) are starting guesses.

## Before the next match

- [ ] Charge the battery fully. It should read about 12.5–13.5 V at rest.
- [ ] Drive hard in Main TeleOp and note the lowest voltage. Set `LOW_VOLTAGE` about 0.5 V below what a healthy run reaches.
- [ ] Note the intake and transfer current while they run normally. Keep `STALL_AMPS` comfortably above it.
- [ ] Block the intake by hand. It should stop and show `JAMMED` after half a second.
- [ ] If drivers find the ramp sluggish, raise `ACCEL_LIMIT` to about 6. Setting it to 0 turns it off.

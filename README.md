# Crypto Bots 36873 · BIOBUZZ

FTC TeamCode for the Austin GEMS League, 2026–2027. The competition robot uses a mecanum drive, a fixed hood on a rotating turret, and a turret-mounted webcam. The December 12 build target is one-gamepad HIVE scoring, same-side FLOWER collection and a timed return to park.

## Start here when the parts arrive

1. **Print the [five-page pit checklist](doc/pit-checklist.pdf)** on US Letter. Record the actual hub and port for each device on page 1. Use pages 2–4 for calibration and TeleOp, and print one copy of page 5 for each autonomous route you test.
2. **Follow the [commissioning guide](doc/commissioning.md)** at the robot. Begin with **Crypto Bots - Hardware Check** on the Driver Station and press **INIT**.
3. **Open the [file-by-file code guide](doc/code-guide.md)** to find where each measurement goes in Android Studio, how the match programs use it, and which test exercises it.

## Open, build and deploy

Open this repository’s root folder in Android Studio. On the team Mac it is `~/Documents/FTC/crypto-bots-code-`. Select **TeamCode** in the run configuration. In the Android view expand **TeamCode → java → org.firstinspires.ftc.teamcode**. The separate **FtcRobotController** module supplies FIRST’s SDK and examples.

From the repository root, run:

```sh
./gradlew :TeamCode:testDebugUnitTest :TeamCode:assembleDebug
```

Android Studio supplies the JDK and SDK paths when running Gradle inside the IDE. For a clean terminal on the team Mac:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
```

The APK is at `TeamCode/build/outputs/apk/debug/TeamCode-debug.apk`. When the Control Hub is connected and selected in Android Studio, **Run TeamCode** installs the Robot Controller app. Select the OpMode on the paired Driver Station. The project uses [FIRST SDK v12.0](https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/tag/v12.0). See [FIRST’s SDK notes](doc/FIRST-SDK-README.md).

## Project map

| TeamCode package | What belongs here |
| --- | --- |
| [config](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config) | Hub names, measured drive and mechanism values, turret/camera geometry, scoring settings and autonomous profiles |
| [subsystems](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems) | Drive, shared belts, blocker, ramp, flywheel, paired turret, and the shared scoring sequence |
| [vision](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision) | NexiGo stream, BIOBUZZ CELL recognition and aiming |
| [opmodes/teleop](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop) | Robot-relative driver controls |
| [opmodes/autonomous](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/autonomous) | Start selection, route following and autonomous decision logic |
| [opmodes/tests](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests) | Driver Station commissioning programs |
| [gobilda](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/gobilda) | Original mecanum reference and its relationship to this redesign |
| [Local tests](TeamCode/src/test/java/org/firstinspires/ftc/teamcode) | Repeatable software checks that run on the Mac |

## One-gamepad TeleOp

Select **Crypto Bots - Match TeleOp**. During INIT, select red with D-pad left or blue with D-pad right. The chassis stays under driver control during aiming. An omitted alliance selection disables automatic scoring.

| Control | Action |
| --- | --- |
| Left stick / right stick X | Drive forward, backward and sideways / rotate chassis |
| Hold left stick click | Drive at reduced speed |
| Right bumper / left bumper | Collect / reverse the shared intake and transfer belts |
| A | Toggle the FLOWER ramp down or up once per press |
| Hold left trigger | Track your HIVE and bring the flywheel up to the measured scoring speed |
| Tap right trigger while READY | Release one batch. Keep left trigger held to continue |
| Release left trigger | Cancel the batch, stop the flywheel and pause turret tracking |

A deployed ramp inhibits batch release. The blocker closes and the belts stop at batch timeout, loss of aim, change of CELL, or loss of flywheel speed. After an interruption, keep left trigger held to let the turret reacquire and press right trigger again when READY. A piece already beyond the blocker can still exit. Release the intake bumper when storage reaches four. Without a piece sensor, the driver manages the TeleOp count.

## Master robot record

| Mechanism | Team-reported design | Verify during assembly |
| --- | --- | --- |
| Mecanum drive | Four 104 mm wheels, four 312 RPM motors with wired encoders | Hub ports, names, orientation, encoder signs and travel per tick |
| Intake and transfer | One 6000 RPM motor drives both through belts | Direction, capacity and belt behavior at the closed blocker |
| Flywheel | Separate 6000 RPM motor, encoder and belt drive | Pulley ratio, target velocity and recovery under load |
| Turret | Two servos, 40-tooth gears driving one 120-tooth ring | Servo mode, neutral, direction, travel and cable clearance |
| FLOWER ramp | One servo, one press per toggle | Stowed and deployed endpoints |
| POLLEN blocker | One servo holds or releases a batch | Endpoints, timing, jam behavior |
| Vision | NexiGo N60 on turret | USB streaming, visibility of both CELL states and calibration |

One gamepad. HIVE primary, FLOWER secondary. Limit controlled pieces to four. No piece sensor reported. The old StarterBot continuous-rotation feeders are excluded from the redesign pending physical confirmation. No hub ports assigned.

Autonomous design: choose alliance, start and partner lane before START. Score preloads, retrieve from a same-side FLOWER when capacity permits, and reserve measured time to park. Validate clearance for the entire robot including the extended ramp. Routes, target readiness and match performance require field testing.

The proposed device names live in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/RobotConfig.java`. In the Driver Station, select **Crypto Bots - Hardware Check** and press INIT to compare names and device types. This check issues no movement commands. Verify wiring, encoder feedback, servo mode, physical directions and webcam streaming separately on the robot.

### Mecanum commissioning

Raise all four wheels clear of the floor. Select **Crypto Bots - Mecanum Drive Test**, press INIT, then START with RB released. Only the four configured drive motors are required. Power is capped at 20%.

1. Use D-pad left/right to select each wheel. Hold RB and push the left stick forward. Confirm the selected physical wheel turns and its encoder count changes. Release RB to stop. Correct mismatched Hub names before continuing.
2. With RB released, tap X to reverse the selected wheel's test sign if its tread would drive the chassis backward. Record the four working signs and the encoder signs during forward motion. The test starts with raw positive commands and forgets sign changes when it exits.
3. With RB released, tap Y for mecanum mode. Check forward, right strafe, and clockwise turn independently on blocks. Once the wheels and directions are verified, repeat briefly on clear floor. Release RB between trials. Record any lateral drift or incorrect roller orientation before using the results for TeleOp or Auto.

## From assembly to a tested configuration

Rebuild and deploy after editing Java calibration values. Keep the measured values in the named configuration file so tests, TeleOp and Auto agree. Bench programs display controls on the Driver Station. Each isolated test needs only its own named devices. The full match programs expect the assembled robot.

| Order | Driver Station program | What to measure or verify |
| --- | --- | --- |
| 1 | Hardware Check → Mecanum Drive Test | Confirm each Hub name, wheel identity, physical direction and encoder feedback. Copy the four working wheel signs into `DriveConfig`. |
| 2 | Drive Calibration | Without RB held, Y selects forward/right/clockwise and X zeros the measurement. Hold RB and use left stick Y. Divide the projected ticks by tape-measured inches or turn angle in radians. Enter all three scales in `DriveConfig`. Recheck on field tiles with the robot loaded. |
| 3 | Intake Belt Test → Ramp Test → Transfer Blocker Test | Determine collection direction and working power, then measure each servo endpoint unlinked first. Enter the results in `MechanismConfig`. Confirm the closed blocker actually retains POLLEN. |
| 4 | Flywheel Test → Batch Feed Test | Verify raw wheel direction and signed encoder speed with an empty feed path. Measure the belt feed fraction and open duration with the discharge path exposed into a tray. Measure loaded blocker closing time. Record motor velocity/tolerance in `MechanismConfig`, batch seconds, closing seconds and feed fraction in `ScoringConfig`. Validate again under actual shot load. |
| 5 | Turret Left Endpoint → Turret Right Endpoint → Turret Test | In positional mode, disengage the other pinion when calibrating each servo. Measure left/center/right positions for the same three physical ring bearings, then test them paired. Include USB cable slack in the travel limits. Record in `AimConfig`. |
| 6 | HIVE Camera Test → HIVE Aim Dry Run | Confirm stable video and the correct alliance cluster from the shooting area. Calibrate at the configured resolution and zoom. Level the camera roll and measure its height, pitch, yaw and offsets. Check calculated opening heights at both settled HIVE positions and through a tip. Verify the accepted height and distance bands and shot trim on the field before enabling match aim. |
| 7 | Match TeleOp → BIOBUZZ Auto | Try one piece first. Test a bump, covered webcam, wrong-alliance tag, HIVE tip and speed drop. Record the time until READY returns, confirm the gate closes on interruption, then test batches up to four. Begin Auto with PARK. |

The turret uses the FTC SDK’s BIOBUZZ cluster pose for the CELL opening. The dry run can move only the turret and cannot enable feed. Observe both CELLs at several legal drive positions before setting `FIELD_CHECK_PASSED`. The turret has no external encoder. The camera supplies aiming feedback; the servo angle displayed in diagnostics is the commanded bearing. A fixed hood and one calibrated flywheel speed define a tested distance band. For lens calibration, use [FIRST’s camera calibration guide](https://ftc-docs.firstinspires.org/en/latest/apriltag/vision_portal/apriltag_camera_calibration/apriltag-camera-calibration.html).

## Autonomous setup and limits

During INIT of **Crypto Bots - BIOBUZZ Auto**, X changes alliance, Y changes the marked start, D-pad left selects the agreed lane, and D-pad right selects the plan. A confirms the displayed setup. Place the robot at that exact mark and heading. Use the Driver Station’s 30-second AUTO timer.

- **PARK** uses the drive and a surveyed loading-zone endpoint. Confirm the ramp is physically stowed. This is the first route to commission.
- **PRELOAD** adds the HIVE shooting point. The robot holds the chassis there while the turret looks for the upward-facing CELL. A failed lock or dip in speed closes the gate. A bounded retry window leaves time to park.
- **FLOWER_CYCLE** adds a pickup at the team’s surveyed same-side FLOWER and a second scoring visit. Verify that collection cannot bring total simultaneous control above four. With no piece counter, elapsed feed time alone cannot establish an empty robot.

In `AutoRoutes`, record profiles for the start/lane combinations the drive team will use. Mark the center divider as x=0 and measure positive x into your own half. Follow the file’s y and heading convention. Measure center positions for the start, shot, pickup and park. Survey the entire straight paths, including the diagonal return to park from an interrupted leg. Allocate the partner a separate corridor. Measure footprint with the turret and ramp extended, then include braking distance and observed localization error in the margin. Time the slowest return including ramp stow and add a practice margin. Approve each profile progressively after practice. Unmeasured profiles stay stationary.

Auto estimates motion from the drive encoders. Wheel slip and an unexpected partner entering the reserved lane are outside that estimate. Practice the clearance margins, agree on lanes before each match, and use STOP if the path becomes occupied. The timer diverts to park based on the route’s reserve and ends powered travel by the software deadline. An out-of-envelope estimate or a stall stops travel.

[Official BIOBUZZ arena and tag locations](https://ftc-resources.firstinspires.org/ftc/game/manual-09) · [Scoring and match timing](https://ftc-resources.firstinspires.org/ftc/game/manual-10) · [Game rules including AUTO interference and piece control](https://ftc-resources.firstinspires.org/ftc/game/manual-11)

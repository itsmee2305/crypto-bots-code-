# Crypto Bots code guide

Start at the driver’s gamepad to follow a match through the code. An **OpMode** is a program you select on the Driver Station. It reads the controls or the autonomous plan, then calls **subsystems** that operate the hardware. Both match programs read the same **config** files.

For your first test session, print the [pit checklist](pit-checklist.pdf) and follow the [commissioning guide](commissioning.md). Record the physical port numbers in the active Hub configuration and on paper. Enter measured calibration values in the Java files listed below, then **Run TeamCode** to install them. In Android Studio, press **Shift twice** and type a filename to open it.

## Match programs

Start here to change what a button does or understand why Auto switched to park.

| File | What it does |
| --- | --- |
| [CryptoBotsTeleOp.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/teleop/CryptoBotsTeleOp.java) | Reads the gamepad during driver control. Maps sticks to chassis motion, A to the ramp, bumpers to belts and triggers to aim and release. |
| [BioBuzzAuto.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/autonomous/BioBuzzAuto.java) | Displays the alliance, starting mark, partner lane and plan during INIT. Checks the selected setup and connects the mission to the physical robot. |
| [AutoMission.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/autonomous/AutoMission.java) | Chooses the next autonomous action. Handles scoring attempts, pickup, ramp stow, time reserved for parking and reasons to stop. |
| [RouteFollower.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/autonomous/RouteFollower.java) | Estimates chassis position and heading from wheel encoders and calculates movement toward a surveyed point. Wheel slip can change the real position. |

## Where measured numbers go

Use the exact field names printed on the pit sheet. A missing value such as `Double.NaN` means that measurement is still needed.

| File | What it does |
| --- | --- |
| [RobotConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/RobotConfig.java) | Defines the exact device names used to look up motors, servos and webcam on the Hub. Use this when a Hardware Check row reports a missing device. |
| [DriveConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/DriveConfig.java) | Stores the four wheel power signs and the measured forward, strafe and turn encoder scales. A reversed wheel or inaccurate measured travel starts here. |
| [MechanismConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/MechanismConfig.java) | Stores signed collection power, ramp and blocker endpoints, and the flywheel’s signed target speed, tolerance and required time at speed. |
| [ScoringConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/ScoringConfig.java) | Stores the belt feed fraction, maximum batch duration and loaded blocker closing time. Use readings from Batch Feed Test. |
| [AimConfig.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/AimConfig.java) | Stores paired turret endpoints, travel limits, webcam lens and mount measurements, accepted CELL heights, shot range and aiming tolerances. Includes the field approval flag. |
| [AutoRoutes.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/config/AutoRoutes.java) | Holds eight distinct survey slots, one per alliance × start × partner lane. Enter the coordinates, clearances, timing and approval flags for the exact slot tested. |

## Subsystems that move the robot

Follow a command from a match program into these files when one mechanism behaves unexpectedly.

| File | What it does |
| --- | --- |
| [Drivetrain.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Drivetrain.java) | Writes power to the four drive motors using the saved signs and reads their encoder positions. |
| [MecanumKinematics.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/MecanumKinematics.java) | Converts forward, sideways and turn commands into wheel powers. Projects wheel movement back into the same three axes for calibration and Auto. |
| [IntakeTransfer.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/IntakeTransfer.java) | Runs the single motor that drives the intake and transfer belts together. A change to its power affects both mechanisms. |
| [Transfer.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Transfer.java) | Commands the POLLEN blocker servo to hold or release pieces at its measured endpoints. |
| [Ramp.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Ramp.java) | Moves the FLOWER ramp between its measured stowed and deployed positions. |
| [Turret.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Turret.java) | Converts one requested ring bearing to two calibrated servo commands. The reported bearing is the command sent to the pair. |
| [Flywheel.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/Flywheel.java) | Commands the launcher motor’s encoder velocity and reads actual speed for the readiness check. |
| [VelocityWindow.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/VelocityWindow.java) | Checks that fresh signed speed readings stay within tolerance long enough. A speed drop resets readiness. |
| [BatchGate.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/BatchGate.java) | Decides whether a new release request may open the blocker and when a batch must end. Revokes release if aim, target identity or readiness changes. |
| [ScoringSystem.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/subsystems/ScoringSystem.java) | Coordinates the flywheel, blocker, belts and ramp with aim readiness. Read this with BatchGate when a trigger press produces no feed. |

## Webcam and HIVE aiming

Follow a camera observation through these four files to see how the turret decides it is aligned.

| File | What it does |
| --- | --- |
| [HiveCamera.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision/HiveCamera.java) | Opens the configured webcam through the FTC VisionPortal, sets up the BIOBUZZ AprilTag processor and supplies new detections. |
| [CellPose.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision/CellPose.java) | Converts a detected CELL opening from camera coordinates into height, horizontal distance and horizontal aiming error using the mount calibration. |
| [HiveObservation.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision/HiveObservation.java) | Filters detections by alliance and opening height. Rejects unusable observations and conflicting upward CELL identities. |
| [HiveAim.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision/HiveAim.java) | Uses fresh observations to search and turn the turret within its measured limits. Reports when the selected CELL is in range and alignment has settled. |

## Tests you run on the Driver Station

Start with Hardware Check at INIT. The commissioning guide gives the controls, test order and pass conditions for each physical check.

| File | What it does |
| --- | --- |
| [HardwareCheck.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/HardwareCheck.java) | Checks the names and types of the 11 configured devices without commanding motion. Verify the physical wiring in the following tests. |
| [MecanumDriveTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/MecanumDriveTest.java) | Selects one raised wheel at a time, shows encoder feedback and lets you try temporary motor signs before testing combined motion. |
| [DriveCalibrationTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/DriveCalibrationTest.java) | Measures projected encoder ticks in forward, right and clockwise trials. Divide by the measured distance or angle to obtain each scale. |
| [IntakeTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/IntakeTest.java) | Runs the shared belts at an adjustable power so you can identify collection direction and usable power. |
| [ServoEndpointTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/ServoEndpointTest.java) | Provides the common manual position controls used by the four individual endpoint tests. Select a named mechanism test on the Driver Station. |
| [RampTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/RampTest.java) | Commands one ramp position at a time to find the stowed and deployed endpoints. |
| [TransferTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/TransferTest.java) | Moves the blocker servo one position at a time to find its closed and open endpoints. |
| [FlywheelTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/FlywheelTest.java) | Runs the separate launcher motor in power or velocity mode and displays encoder feedback. |
| [BatchFeedTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/BatchFeedTest.java) | Opens the blocker and runs the belts for a timed trial into a tray. Use it to measure feed fraction and batch time. |
| [TurretLeftEndpointTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/TurretLeftEndpointTest.java) | Calibrates the left turret servo at the three marked ring bearings with the opposite pinion disengaged. |
| [TurretRightEndpointTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/TurretRightEndpointTest.java) | Repeats the individual calibration for the right servo at the same physical bearings. |
| [TurretTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/TurretTest.java) | Jogs the calibrated pair together. Check smooth movement and camera cable clearance across the permitted travel. |
| [HiveCameraTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/HiveCameraTest.java) | Shows camera status and CELL observations. Check stream health, alliance identity and measured opening heights here. |
| [HiveAimTest.java](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/opmodes/tests/HiveAimTest.java) | Exercises turret tracking with feed inhibited. Use it to check acquisition, loss of view and reacquisition. |

## Tests you run on the Mac

Run `./gradlew :TeamCode:testDebugUnitTest` from the repository root. These use simulated inputs, so they can run with the robot powered off.

| File | What it does |
| --- | --- |
| [MecanumKinematicsTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/subsystems/MecanumKinematicsTest.java) | Checks the four wheel outputs for known commands and the conversion back to chassis motion. |
| [VelocityWindowTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/subsystems/VelocityWindowTest.java) | Checks readiness with a negative speed target, a speed drop and stale samples. |
| [BatchGateTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/subsystems/BatchGateTest.java) | Checks release timing, held triggers, interrupted aim and changes in CELL identity. |
| [HiveObservationTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/vision/HiveObservationTest.java) | Checks alliance selection and rejection of unusable or conflicting CELL observations. |
| [AutoRouteTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/opmodes/autonomous/AutoRouteTest.java) | Checks independent route slots, required measurements, clearance limits and encoder pose calculations. |
| [AutoMissionTest.java](../TeamCode/src/test/java/org/firstinspires/ftc/teamcode/opmodes/autonomous/AutoMissionTest.java) | Simulates a cycle and interruptions to verify parking reserve, ramp stow, retry limits and stopping behavior. |

## Android module and reference files

These files support the app build or explain where project resources go.

| File | What it does |
| --- | --- |
| [build.gradle](../TeamCode/build.gradle) | Builds the team Android app, applies the shared FTC Gradle settings and includes the controller module and JUnit dependency. |
| [OpModeAnnotationProcessor.jar](../TeamCode/lib/OpModeAnnotationProcessor.jar) | SDK-supplied binary for OpMode annotation processing. Team OpMode source is in the Java packages above. |
| [AndroidManifest.xml](../TeamCode/src/main/AndroidManifest.xml) | Supplies the team module’s Android manifest, which is merged with the controller app configuration during the build. |
| [readme.md](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/readme.md) | Navigation note at the root of the team Java package. |
| [README.md](../TeamCode/src/main/java/org/firstinspires/ftc/teamcode/gobilda/README.md) | Links the reviewed goBILDA mecanum example and explains which StarterBot mechanisms differ from this robot. |
| [readme.md](../TeamCode/src/main/res/raw/readme.md) | Identifies the raw-resource folder for optional sounds. |
| [strings.xml](../TeamCode/src/main/res/values/strings.xml) | Android string-resource template for the team module. |
| [teamwebcamcalibrations.xml](../TeamCode/src/main/res/xml/teamwebcamcalibrations.xml) | SDK template for webcam calibration resources. This robot’s HIVE camera reads its team lens measurements from AimConfig. |

## Files at the repository root

Open the folder containing [settings.gradle](../settings.gradle) in Android Studio. That file includes both [TeamCode](../TeamCode) and [FtcRobotController](../FtcRobotController). The controller module contains FIRST’s app infrastructure and examples.

| File | What it does |
| --- | --- |
| [README.md](../README.md) | Team entry point for setup, controls, test order and the hardware record. |
| [build.gradle](../build.gradle) | Defines project-wide Gradle setup. |
| [build.common.gradle](../build.common.gradle) | Defines shared Android build settings used by the team module. |
| [build.dependencies.gradle](../build.dependencies.gradle) | Declares SDK library dependencies for the Android project. |
| [gradle.properties](../gradle.properties) | Supplies project-wide Gradle properties. |
| [gradlew](../gradlew) and [gradlew.bat](../gradlew.bat) | Launch the project’s Gradle wrapper on Mac/Linux and Windows respectively. The [wrapper properties](../gradle/wrapper/gradle-wrapper.properties) specify which Gradle distribution it uses. |
| [FIRST SDK notes](FIRST-SDK-README.md) | Upstream SDK documentation and release history. |

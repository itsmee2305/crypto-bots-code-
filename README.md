# crypto-bots-code-
ftc

## Crypto Bots 36873 · BIOBUZZ

Austin GEMS League. Baseline is FIRST SDK v12.0. Open the repository root in Android Studio and run `./gradlew :TeamCode:assembleDebug`. The FTC SDK notes are in [doc/FIRST-SDK-README.md](doc/FIRST-SDK-README.md).

### Master robot record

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

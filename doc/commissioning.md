# Crypto Bots 36873 | BIOBUZZ commissioning checklist

**First OpMode: Crypto Bots - Hardware Check. Press INIT and read all 11 rows.** Once the names match, test the wheels with the robot on blocks. Start with empty mechanisms and use one operator on the gamepad and one person watching the robot.

Bring the [printable pit checklist](pit-checklist.pdf) to the field. Use the [file-by-file code guide](code-guide.md) to find each setting, subsystem and test in Android Studio.

## 1. Trace and name the hardware

With robot power off, trace each wire from its device to the **actual hub and printed port number**. Write both in the last column. Identify front from the POLLEN intake end, then left/right from the robot's perspective facing forward. Label the two turret servo leads as a permanent pair. Connect the five reported motor encoders to the matching numbered encoder port on the same hub as each motor's power lead. Those encoders are read through their motors. All four servo entries expect positional operation. Set the two goBILDA dual-mode turret servos to positional mode. Verify the ramp and blocker servo models support positional operation and set their mode if programmable.

| Physical device | Driver Station entry | Exact name | Actual hub + port |
| --- | --- | --- | --- |
| Front-left drive motor | Motors → installed 312 RPM motor model | `left_front_drive` | __________ |
| Front-right drive motor | Motors → installed 312 RPM motor model | `right_front_drive` | __________ |
| Back-left drive motor | Motors → installed 312 RPM motor model | `left_back_drive` | __________ |
| Back-right drive motor | Motors → installed 312 RPM motor model | `right_back_drive` | __________ |
| Intake + transfer belt motor | Motors → installed 6000 RPM motor model | `intake` | __________ |
| Separate belt-driven flywheel motor | Motors → installed 6000 RPM motor model | `launcher` | __________ |
| First turret servo | Servos → Servo | `turret_left` | __________ |
| Second turret servo | Servos → Servo | `turret_right` | __________ |
| Deployable FLOWER ramp servo | Servos → Servo | `ramp` | __________ |
| POLLEN blocker servo | Servos → Servo | `pollen_blocker` | __________ |
| NexiGo N60 | USB webcam | `Webcam 1` | Record USB port: __________ |

1. Read the motor model/gear ratio from each label or purchase record before choosing its motor type. RPM alone does not uniquely identify a dropdown entry.
2. Connect the N60 and both hubs. Power up, connect the Driver Station to the Control Hub, then open **⋮ → Configure Robot → New**. Use **Scan** if needed. Open the Control Hub portal and confirm the Control Hub and Expansion Hub both appear.
3. Open the hub from the wire trace. Under **Motors** or **Servos**, select the corresponding physical port, choose its device type, and enter the exact name above. Tap **Done** back through each screen. The webcam appears at the USB device level. Keep the capital W and the space in `Webcam 1`.
4. Save the new configuration under a recognizable name such as `CryptoBotsBIOBUZZ`, activate it, and verify that name on the main Driver Station screen. The shared intake/transfer motor has one entry. The redesigned robot uses the four positional servos listed above.

[FIRST dual-hub setup](https://ftc-docs.firstinspires.org/en/latest/hardware_and_software_configuration/configuring/configuring_dual_hubs/configuring-dual-hubs.html) · [Motor configuration](https://ftc-docs.firstinspires.org/en/latest/hardware_and_software_configuration/configuring/configuring_dc_motor/configuring-dc-motor.html) · [Servo configuration](https://ftc-docs.firstinspires.org/en/latest/hardware_and_software_configuration/configuring/configuring_servo/configuring-servo.html) · [External webcam setup](https://ftc-docs.firstinspires.org/en/latest/hardware_and_software_configuration/configuring/configuring_external_webcam/configuring-external-webcam.html)

## 2. Install the code and find the settings

1. Open `~/Documents/FTC/crypto-bots-code-` in Android Studio on the team Mac. Open the folder that contains `settings.gradle`. Let Gradle sync finish. In the **Android** view, expand **TeamCode → java → org.firstinspires.ftc.teamcode → config**. Double Shift and a filename also opens it.
2. Power the Control Hub from the robot battery. Connect the Mac by a USB data cable to the Control Hub's **USB-C** port. Select **TeamCode** as the run configuration, select the **Control Hub** in the device dropdown, and click the green **Run** arrow. Wait for installation and the Driver Station to reconnect.
3. Connect the gamepad to the Driver Station. On an F310/Xbox-style pad use **Start + A** for User 1. On a PS4-style pad use **Options + Cross**. Check that the User 1 icon responds.
4. In **TeleOp**, select **Crypto Bots - Hardware Check** and tap **INIT**. All 11 lines should read **Configured**. If a row says **Missing or wrong type**, correct the entry in the active Driver Station configuration and rerun INIT. This check reads names/types. A configuration can pass with physical leads crossed or a motor unplugged.
5. For the other bench tests, select the named TeleOp, tap **INIT → ▶ START**, run the test, then **■ STOP**. Each name below has the prefix **Crypto Bots -**. **Measurements persist only after you edit the corresponding Java fields and Run TeamCode again.** Keep each shared value in its config file.

[FIRST Android Studio deployment and gamepad instructions](https://ftc-docs.firstinspires.org/en/latest/programming_resources/tutorial_specific/android_studio/creating_op_modes/Creating-and-Running-an-Op-Mode-%28Android-Studio%29.html)

## 3. Get the chassis driving

1. **Mecanum Drive Test**, robot raised. Release RB first. D-pad left/right selects a wheel. Hold RB and push left stick forward slightly. Confirm only that named wheel moves and its encoder tick count changes. Fix a crossed name or disconnected encoder before adjusting direction.
2. With RB released, tap **X** to flip the selected sign if the bottom of its tread moves forward instead of backward for a forward drive command. Repeat for all four. Copy the four displayed **signs** (`1` or `-1`) into **DriveConfig.java** under `FRONT_LEFT_SIGN`, `FRONT_RIGHT_SIGN`, `BACK_LEFT_SIGN`, and `BACK_RIGHT_SIGN`. The test starts with fresh signs each time.
3. In that same test, release RB and tap **Y** for mixed mecanum. Hold RB for each short command. Check left stick forward, left stick right, then right stick right for clockwise rotation. Repeat on clear tiles after checking wheel installation. **Run TeamCode** with the saved signs.
4. **Drive Calibration**, robot on tiles at a marked pose. Release RB, tap **Y** for the desired axis, then **X** to zero the counts. Hold RB and push left stick forward to move along that axis. Release and measure the actual motion with a tape or angle mark. Zero and repeat each axis. Enter the following **positive** ratios in **DriveConfig.java**. A negative projected count during verified positive movement calls for an encoder/sign check.

| Axis | Field | Calculation |
| --- | --- | --- |
| FORWARD | `FORWARD_TICKS_PER_INCH` | Forward ticks ÷ forward inches traveled |
| RIGHT | `RIGHT_TICKS_PER_INCH` | Right ticks ÷ right inches traveled |
| CLOCKWISE | `CLOCKWISE_TICKS_PER_RADIAN` | Clockwise ticks ÷ clockwise radians turned. A measured 90° is π/2 radians. |

## 4. Commission collection, gates and flywheel

1. **Intake Belt Test.** Start at its low power cap. RB + left stick Y runs the belts. With RB released, D-pad up/down changes the cap. Find the direction and power that reliably brings POLLEN from the front roller to storage. Copy the displayed **signed raw power** to `MechanismConfig.COLLECT_POWER`.
2. **Ramp Test**, then **Transfer Blocker Test**. Establish first direction with the linkage disengaged. D-pad left/right changes the selected position by 0.01, LB gives coarser steps, and **hold RB + tap A** commands the selection. Approach the working endpoints in small steps on the assembled linkage. Record **Last commanded** in **MechanismConfig.java** as `RAMP_STOWED`, `RAMP_DEPLOYED`, `BLOCKER_CLOSED`, and `BLOCKER_OPEN`. Verify the closed blocker holds the queue. **Run TeamCode**.
3. **Flywheel Test**, feed path empty. Release RB. D-pad up/down adjusts signed power, RB spins, and releasing RB stops. Check wheel direction and changing encoder ticks. With RB released, **Y** changes to velocity mode, then D-pad changes the signed target in 25 ticks/s steps. Observe settled speed and recovery. Enter the selected **motor encoder ticks/s** in `MechanismConfig.FLYWHEEL_TARGET_TPS`; use a measured positive error band smaller than the target magnitude in `FLYWHEEL_TOLERANCE_TPS`. `FLYWHEEL_STABLE_SECONDS` is required time in-band. The reported 6000 RPM is a motor rating and is a different unit from this setting.
4. **Batch Feed Test**, with the discharge path open to a tray and clear of the flywheel. Begin with one piece and repeat up to four. With RB released, D-pad up/down selects feed fraction. Hold RB to open the gate and run the feed, release as the last piece clears. The test stops a trial at 5 seconds. Enter the verified fraction in `ScoringConfig.FEED_FRACTION` and the measured batch-open time in `BATCH_SECONDS`. From video or timed trials, measure loaded time from command to fully closed and set `GATE_CLOSE_SECONDS` to cover the slowest observed closure. Recheck after installing the complete transfer. **Run TeamCode**.

## 5. Commission turret and camera

1. Run **Turret Left Endpoint** and **Turret Right Endpoint** individually. Disengage the other pinion while measuring each, so the pair cannot fight. Use the endpoint-test controls from step 4. Mark three common turret bearings with the webcam cable routed for match use. Measure actual left angle (negative), center (0) and right angle (positive) with clearance on both sides.
2. In **AimConfig.java** enter `LEFT_LIMIT_DEG`, `RIGHT_LIMIT_DEG`, and six measured servo commands: `LEFT_SERVO_AT_LEFT`, `LEFT_SERVO_AT_CENTER`, `LEFT_SERVO_AT_RIGHT`, `RIGHT_SERVO_AT_LEFT`, `RIGHT_SERVO_AT_CENTER`, `RIGHT_SERVO_AT_RIGHT`. Reassemble centered and **Run TeamCode**. **Turret Test** uses RB + right stick X to jog both servos together. Check for smooth travel and cable clearance throughout.
3. **HIVE Camera Test** starts the stream during INIT. Use a correctly sized BIOBUZZ cluster on the practice HIVE and check its identity in both tip states. Missing or stale observations need attention before scoring. At the configured **640 × 480** and fixed zoom, follow FIRST's camera calibration method. Copy the measured lens matrix values in pixels to `FX`, `FY`, `CX`, `CY`. [FIRST calibration procedure](https://ftc-docs.firstinspires.org/en/latest/apriltag/vision_portal/apriltag_camera_calibration/apriltag-camera-calibration.html)
4. Level camera roll. Enter lens height **above the tile** in `CAMERA_HEIGHT` and camera offset from the **flywheel exit** in `CAMERA_RIGHT` and `CAMERA_FORWARD` (inches, right/forward positive). Set `CAMERA_PITCH_DEG` positive upward and `CAMERA_YAW_RIGHT_DEG` positive rightward. Begin with `SHOT_TRIM_RIGHT_DEG = 0.0` as the initial optical alignment assumption. Rebuild and redeploy.
5. Run **HIVE Camera Test** again. Record derived opening heights for each up/down CELL and during tips at the intended shooting marks. Set `UP_HEIGHT_MIN` and `UP_HEIGHT_MAX` to a band that distinguishes the upward CELL at both settled positions. Correct mount/calibration if heights overlap. Measure horizontal flywheel-exit-to-opening distance at your first fixed practice mark; enter a narrow **provisional practice band** around it in `MIN_DISTANCE` and `MAX_DISTANCE`. Keep `FIELD_CHECK_PASSED = false`. Deploy.
6. **HIVE Aim Dry Run.** At INIT, D-pad left selects red, right selects blue. After START, release then hold RB. Verify it tracks only your upward CELL, clears alignment when obscured or tipped, reacquires after chassis rotation, and stops at the travel limits. This test keeps feed inhibited. After these checks pass, set `FIELD_CHECK_PASSED = true` and deploy for the supervised **one-piece practice** below. Keep this provisional speed/range out of competition until confirmed by actual scores.

## 6. Prove one-gamepad TeleOp on the practice field

1. At the fixed practice mark, load **one** POLLEN, keep the ramp stowed, select **Match TeleOp**, and choose alliance at INIT (D-pad left red / right blue). Press START. Left stick translates robot-relative; right stick X turns. Left-stick click reduces drive speed. RB collects, LB reverses, and A toggles the ramp.
2. Hold LT to spin up and track. Wait for **READY**, then tap RT once with LT still held. Record opening reached, commanded speed and distance. Release LT to cancel. Only advance one controlled variable at a time between trials. Save the signed speed and its measured tolerance in **MechanismConfig.java**, horizontal trim and verified range limits in **AimConfig.java**, and re-deploy after each edit. Verify the boundaries with repeated scores before expanding the band. Keep the operating band narrow if the shooter is most consistent at one distance.
3. With empty feed, provoke loss of aim and verify the blocker closes, the belts stop, the turret reacquires, and a new press is needed. Repeat with up to four POLLEN under actual load. Measure how long the flywheel takes to recover and confirm it closes on lost speed. Record confirmed values in the shared config and keep an identifiable tested commit before a meet.

## 7. Set up Autonomous one route at a time

1. In **AutoRoutes.java**, find the `static { ... }` block immediately above `forSelection`. Each exact alliance × start mark × partner lane has an independent route. Example selection line for only one slot: `Route route = forSelection(true, Start.AUDIENCE, Lane.A);` (`true` red, `false` blue). Enter assignments inside this block for the measured slot, e.g. `route.park = new Point(/* measured x */, /* measured y */);` with both comments replaced by actual numbers before building.
2. Establish x=0 at the divider, +x into your own half. Choose +y so a robot facing +y has +x on its right. Mark a repeatable y origin. Record center positions in **inches**. Heading is clockwise degrees from +y. Wheel encoders estimate position after that initial placement. Keep the same reference for all points on the profile.
3. For **PARK** fill `start`, `park`, `startHeadingDegrees`, corridor edges `xMin/xMax/yMin/yMax`, `footprintRadius`, `errorMargin`, `driveLegTimeout`, and `parkReserveSeconds`. Include the outermost deployed mechanism in the radius and measured braking/pose errors in the margin. The corridor must contain the full robot and exclude the partner's entire reserved lane. Check all direct return paths for structures and measure the worst return including ramp stow. The code requires `xMin >= 0`, error margin greater than arrival tolerance, and a positive reserve below its 29 s deadline. Survey the slot before setting `parkSurveyed = true`. Deploy and time PARK first with the ramp physically stowed.
4. For **PRELOAD** add `shot` and `aimTimeout` for a measured spot inside the validated range. Recheck route containment and the fallback park path before setting `shotSurveyed = true`. Deploy and test with one piece, then practice the preload sequence. A timed-out shot is an attempted batch, not proof storage emptied.
5. For **FLOWER_CYCLE** add `flower`, `collectSeconds`, and `rampSettleSeconds`. Verify the ramp can deploy, collect and stow **at that pickup pose**, and that the return reserve covers stow and travel. Only enable `flowerSurveyed` and `fourPieceLimitProven` after establishing that this routine can prevent taking a fifth piece, including after a partial batch or jam. With capacity uncertain, use the verified PRELOAD or PARK plan.
6. On the Driver Station select **Autonomous → Crypto Bots - BIOBUZZ Auto**. Enable the 30-second AUTO timer. INIT, then use **X** for alliance, **Y** for start, **D-pad left** for partner lane, and **D-pad right** for the plan. Confirm the displayed values and exact placement, then press **A** to arm. START on the field cue. A profile with missing measurements stays stationary. During practice test a lost CELL, interrupted pickup and the late return to park. Encoder estimates cannot see an unexpected partner in the corridor.

[Official BIOBUZZ match details](https://ftc-resources.firstinspires.org/ftc/game/manual-10) · [Game rules for AUTO and piece control](https://ftc-resources.firstinspires.org/ftc/game/manual-11)

## Quick fault lookup

| What you see | First check |
| --- | --- |
| No Crypto Bots tests in Driver Station | Confirm Android Studio deployed **TeamCode** to this Control Hub. Check the TeleOp selector. |
| `Missing or wrong type` | Active config file, hub identity, exact name/capitalization and dropdown type. |
| Hardware Check passes but wrong wheel moves | Trace and correct the physical port-to-name mapping. |
| Match drive stationary | Enter all four signs in DriveConfig, deploy, and verify User 1. |
| NaN in derived camera telemetry | Supply the lens and mount measurements in AimConfig, deploy and repeat Camera Test. |
| Turret tracks but no READY | Check alliance, stowed ramp request, fresh own upward CELL, stable in-band velocity, approved range, six turret endpoints, four gate/ramp endpoints, all three ScoringConfig values and field check. |
| Auto says stopped | Read its Setup/Reason, exact selected slot, survey flags, drive signs/scales and A confirmation. |

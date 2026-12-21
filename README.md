# TitanCam

TitanCam is an Android camera app for the **standard Unihertz Titan 2 Elite**, based on Mark Harman's Open Camera 1.57. Its package name is `no.titancam.camera`, so it can be installed alongside other camera apps. Photos are saved to `DCIM/TitanCam` by default.

Please use English for repository documentation, issues, and pull requests.

## Test release 0.2.0

- The viewfinder fills the screen by default. The framing button switches between **Fill the screen** and **Show entire frame**. TitanCam saves the choice separately for photos and videos. Full-screen mode crops only the preview and hides the navigation bar. Swipe from the edge to bring back system navigation.
- The zoom bar has **1×**, **2×**, and **10×** buttons and a slider from 2× up to the highest available zoom, capped at 10×. On the firmware tested, TitanCam uses the main camera and labels the zoom **Digital**. When Android exposes a logical camera, the camera driver can switch lenses in response to the requested zoom ratio.
- The dedicated flash button cycles through off, auto, and on in photo mode. In video mode it toggles the continuous light. The available options depend on the active camera.
- TitanCam uses **FUNC1** as a shutter button when Unihertz delivers the key event to the open app. On the test phone, Android's input log recorded four further FUNC1 presses that never reached TitanCam. The Unihertz shortcut can open the app. The standard camera key, volume keys, and optional spacebar shutter are supported while TitanCam is open.

## Earlier test releases

- On the Titan 2 Elite, TitanCam selects Camera2 during first-run setup when the available cameras meet Open Camera's requirements. Since 0.1.1 it can also identify the Elite by its firmware name. If you are upgrading from 0.1.0, switch APIs under **Settings → Camera API**. Open Camera's existing preview keeps the aspect ratio of the selected capture mode and format. The legacy zoom slider, clock, battery, and storage indicators are hidden by default to save space. Pinch to zoom is supported.
- The spacebar takes a photo or starts and stops video. You can turn it off under **More camera controls**. The phone's shortcut settings can assign the red side button to open **TitanCam**. [Unihertz on the side button and display](https://www.unihertz.com/products/titan-2-elite)
- **Freeze motion (experimental)** is under **Photo settings**. Use standard photo mode with auto ISO and flash off. With a recent meter reading, TitanCam aims for 1/250 s if the camera would otherwise choose a longer exposure. It requests Camera2 exposure-time priority when the camera reports support. With manual sensor control, TitanCam can calculate ISO from the metered exposure and reduce the shutter-speed increase when ISO hits the sensor limit. The result can be noisier or darker. The option is off by default. [Android exposure priority documentation](https://developer.android.com/reference/android/hardware/camera2/CaptureRequest.html#CONTROL_AE_PRIORITY_MODE)
- **Settings → About → Copy to clipboard** reports the firmware, public Camera2 IDs, focal lengths, focus modes, and supported exposure controls. Take a photo before opening the menu to include the shutter speed, ISO, autofocus state, and active physical camera ID (if available) for the last photo in the open camera session. A value of `null` means the camera did not report it.

## Titan 2 Elite findings

| Question | Findings and implications for TitanCam |
| --- | --- |
| Can a regular APK use the physical 2× camera? | Unihertz lists a main camera and a telephoto camera. On the firmware tested by the GCam port developer, the telephoto and logical multi-camera were reserved for system apps. The port's 2× button crops the main camera. Use the Unihertz camera for optical telephoto until a public Camera2 ID or an accessible logical camera is confirmed on Android 17. An optical 2× label requires that confirmation. [Unihertz](https://www.unihertz.com/products/titan-2-elite) · [GCam port findings](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [AOSP system cameras](https://source.android.com/docs/core/camera/system-cameras) |
| Why does focus miss? | The GCam port reports two tap-to-focus bugs. Focus tracking prevented the autofocus trigger, and tap coordinates were offset. Open Camera calculates the focus area from the preview and triggers AF where supported. Test a nearby and distant subject in the same frame. If the optical telephoto is also soft in the Unihertz app, test several distances and positions in good light to check for minimum focus distance, repeatable focus hunting, or uneven sharpness. [GCam port](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [Open Camera help](https://opencamera.sourceforge.io/help.html) |
| Why can a quickly taken photo still blur? | Shutter lag, exposure time, and time until the next shot are separate measurements. Shorter exposures freeze subject motion. Optical stabilization reduces camera shake. Google's HDR+ combines multiple frames to improve signal and dynamic range. Standard HDR bracketing can produce ghosting around moving subjects. Start with 1/125–1/250 s for single shots indoors and 1/500 s for faster subjects in good light. [Google Research on HDR+](https://research.google/pubs/burst-photography-for-high-dynamic-range-and-low-light-imaging-on-mobile-cameras/) · [Google on HDR bracketing](https://research.google/blog/hdr-with-bracketing-on-pixel-phones/) |
| How should the viewfinder use the display? | The 4.03-inch screen is 1080 × 1200. Before system insets, a centered 3:4 portrait preview occupies 900 × 1200, leaving 90 pixels on each side. Show the entire captured frame when that option is selected, support pinch to zoom, and keep controls over the subject to a minimum. A full-screen 16:9 video preview should mark the exact recording frame and use the same coordinate transform for tap-to-focus. Test actual window dimensions, display density, system insets, and both orientations. [Unihertz display specifications](https://www.unihertz.com/products/titan-2-elite) · [GCam port findings](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) |
| Can TitanCam replace the system camera? | You can launch it from the app icon or programmable side button. On Android 11 and later, generic capture intents from newer apps normally go to preinstalled camera apps. Another app can target TitanCam explicitly. [Android system default camera behavior](https://developer.android.com/about/versions/11/behavior-changes-11#media-intent-actions) |
| What changes on Android 17? | Unihertz rolled out Android 17 to the standard model in December 2026. The update notes do not confirm a change to telephoto access. Other owners also report that Android rejects Illuminati GCam as an older app. The precise reason requires the APK manifest or an installation log. TitanCam targets API 36 and uses its own package name. [Unihertz OTA announcement](https://www.unihertz.com/blogs/news/titan-2-elite-upgrades-to-android-17) · [GCam thread](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [Android min and target SDK documentation](https://developer.android.com/guide/topics/manifest/uses-sdk-element) |

### Initial Android 17 measurements

- Firmware `Titan 2 Elite_V02.00.09` reports the model as `Titan 2`. ADB showed a physical resolution of 1080 × 1200 and an active resolution of 1076 × 1200.
- The camera service reported two public cameras and two system cameras. The main camera has a 5.59 mm focal length and the front camera has a 2.31 mm focal length. The 6.80 mm telephoto and the logical camera that groups the two rear sensors are system-reserved. The public main camera reported manual sensor control, no dedicated exposure-time priority mode, and no active optical stabilization in Camera2.
- Two indoor JPEGs taken with the legacy camera API were saved at 8192 × 6144, about 1/14 s, and ISO 2226–2235. Three JPEGs in standard Camera2 mode used about 1/15–1/17 s and ISO 1897–2549. Continuous autofocus reported that it had not found focus for two Camera2 shots. The third reported a focus lock.
- A 13.7-second 1080p clip with the legacy camera API contained 182 video frames, averaging about 13.4 fps. A Camera2 clip shorter than one second was close to 30 fps. The main camera also advertises a fixed 30 fps mode. A longer Camera2 recording would help validate the short clip's result.
- Before the update, the camera chose 1/15–1/17 s with Freeze motion enabled. Two photos taken with the updated mode in 0.1.1 were saved at 7.50 ms (about 1/133 s) and ISO 19,200. That was the sensor's reported ISO limit and gave an exposure about eight times shorter in similar light. The firmware reported `FLASH_REQUIRED` during metering with flash off. Autofocus still reported `PASSIVE_UNFOCUSED` for both photos.
- A physical button press registered as Linux key code 249, which the firmware key layout maps to `FUNC1`. TitanCam logged no standard camera or focus key for that press. Unihertz shortcut settings provide separate actions for short, double, and long presses.

## On-device comparisons

1. Start with the Unihertz camera and TitanCam at 1×. Use the same framing, light, displayed resolution, and JPEG format. Repeat outdoors in daylight and in typical indoor light. Take at least ten photos at each setting of a subject moving at roughly the same speed. Compare the proportion of sharp photos and the EXIF Exposure Time and ISO fields. If needed, use video from another device to measure shutter lag and time until the next shot. Sounds and UI animations alone do not establish when the exposure occurred.
2. Repeat with **Freeze motion** enabled and flash off. If static details are sharp but the subject streaks in the direction of motion, check shutter speed. If the background is sharp and the subject is out of focus, try tap-to-focus and Open Camera's **Optimise focus for → Quality** setting. Compare with **Latency** to see whether the focus improvement is worth any additional delay.
3. Compare 1× and 2× on a distant subject in daylight. Check the reported focal length and active physical camera ID alongside EXIF and field of view. Test minimum focus distance again in the Unihertz camera at several distances. Switch between the apps so only one is holding the camera open.
4. Check that taps near the preview edges focus on the intended subject. Confirm that **Show entire frame** matches the saved JPEG and that one spacebar press takes one photo. Test portrait and landscape, the front camera, playback, and 1080p video before testing higher recording modes.

For stationary subjects in low light, compare separate samples using HDR, night mode, and the vendor's Camera2 extensions. Available extensions vary by camera. Measure which modes give the highest proportion of sharp photos on the phone before prioritizing more advanced image processing. [Android camera extensions](https://developer.android.com/media/camera/camera-extensions)

## USB debugging

With the phone unlocked and USB debugging authorized, follow the debug build with `adb -d logcat -v time -s TitanCam:D`. On firmware that filters out debug messages, enable just the app's log tag for the current session with `adb -d shell setprop log.tag.TitanCam D`. The log shows standard camera and focus key events when the app receives them, capture requests, Camera2 results, and video start and stop events. The system can handle a button configured to launch an app before TitanCam receives a key event. Try the button from the home screen and while TitanCam is open. Use a test subject when comparing photos or video.

## Build and license

Build with JDK 17 and Android SDK 36.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. This test build is signed with the build environment's debug key.

Based on [Open Camera 1.57, commit 9f586f34](https://sourceforge.net/p/opencamera/code/ci/9f586f341547e26444860fbbc3bd223ffd9b4796/tree/). Open Camera is © Mark Harman. TitanCam is licensed under the [GPL v3 or later](gpl-3.0.txt). See the [upstream notes](opencamera_source.txt) and original license files for source information and third-party credits.

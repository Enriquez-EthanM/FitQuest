# Squat Counter Implementation Summary

## Overview
MediaPipe-based squat counter has been successfully added to Module 3 of the FitQuest app.

## Files Created

### 1. **SquatCounterScreen.kt** - Main UI Screen
- Location: `module3/SquatCounterScreen.kt`
- Features:
  - Camera permission handling with automatic request
  - Real-time camera preview using CameraX
  - Squat count display at bottom of screen
  - Reset button to clear count
  - Back navigation
  - Loading states and permission checks

### 2. **SquatDetector.kt** - MediaPipe Integration
- Location: `module3/SquatDetector.kt`
- Features:
  - MediaPipe Pose Landmark detection
  - Real-time joint angle calculation
  - Squat detection algorithm:
    - Detects knee angle (bilateral)
    - Squat threshold: Knee angle < 90°
    - Standing threshold: Knee angle > 160°
    - Increments counter on complete squat cycle
  - Image processing and bitmap conversion
  - Error handling and logging

## Files Modified

### 1. **Screens.kt**
- Added `SquatCounter` screen route

### 2. **MainActivity.kt**
- Imported `SquatCounterScreen`
- Added navigation route for squat counter

### 3. **build.gradle.kts**
- Added MediaPipe dependency: `com.google.mediapipe:mediapipe-tasks-vision:0.10.8`
- Added CameraX dependencies:
  - `androidx.camera:camera-core:1.3.0`
  - `androidx.camera:camera-camera2:1.3.0`
  - `androidx.camera:camera-lifecycle:1.3.0`
  - `androidx.camera:camera-view:1.3.0`

### 4. **NavigationComponents.kt**
- Added Squat Counter button to bottom navigation bar
- Uses FitnessCenter icon
- Replaced Personalization button in nav bar (was moved to drawer menu)

### 5. **AndroidManifest.xml**
- Added `<uses-permission android:name="android.permission.CAMERA" />`

## How It Works

### Squat Detection Algorithm
1. **Pose Detection**: MediaPipe detects 33 body landmarks from camera feed
2. **Angle Calculation**: Calculates knee angle using:
   - Hip position (landmarks 23/24)
   - Knee position (landmarks 25/26)
   - Ankle position (landmarks 27/28)
3. **State Tracking**:
   - Down state: Knee angle < 90° (full squat)
   - Up state: Knee angle > 160° (standing)
4. **Counter Increment**: Completes 1 rep when:
   - User goes down (enters squat)
   - User comes back up (exits squat)

### Performance
- Front camera used for better pose visibility
- Real-time processing at video frame rate
- Bilateral (both legs) tracking for accuracy
- Averaged angle reduces false positives

## Usage

1. **Open Squat Counter**: Tap the fitness icon in the bottom navigation bar
2. **Grant Permission**: Allow camera access when prompted
3. **Start Squatting**: Stand in front of camera and perform squats
4. **View Count**: Real-time squat count displays at bottom
5. **Reset**: Tap "Reset" button to start counting again

## Requirements

- **Camera**: Device must have front-facing camera
- **Runtime Permission**: Camera permission must be granted
- **OS**: Android 7.0+ (minSdk 25)

## Future Enhancements

- [ ] Add rep sets tracking
- [ ] Save workout history
- [ ] Add form analysis feedback (depth, speed)
- [ ] Support for other exercises (lunges, push-ups)
- [ ] Add audio feedback/voice counting
- [ ] Integration with workout tracking system
- [ ] Video recording of form
- [ ] Calibration for different heights

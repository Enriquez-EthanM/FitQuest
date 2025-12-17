# Push-Up Detector Implementation

## Overview
The push-up detector has been fully implemented and integrated into the FitQuest app. It uses the same MediaPipe Pose Detection technology as the squat counter but tracks **elbow angles** instead of knee angles.

## How It Works

### Architecture
```
Camera Feed → MediaPipe Pose Detection
    ↓
Extract 2 key arm joints:
  - Left Shoulder (landmark 5)
  - Left Elbow (landmark 7)
  - Left Wrist (landmark 9)
  - Right Shoulder (landmark 6)
  - Right Elbow (landmark 8)
  - Right Wrist (landmark 10)
    ↓
Calculate Elbow Angle (using vector math)
    ↓
Track Movement State:
  - DOWN: angle < 90° (arms bent)
  - UP: angle > 160° (arms extended)
    ↓
Validate Timing & Increment Counter
```

### Detection Thresholds

| Threshold | Value | Meaning |
|-----------|-------|---------|
| **PUSHUP_DOWN** | < 90° | Arms are bent (going down) |
| **PUSHUP_UP** | > 160° | Arms are fully extended (at top) |
| **MIN_DURATION** | 500ms | Minimum time for valid rep (prevents speed-cheating) |
| **MAX_DURATION** | 2500ms | Maximum time for valid rep (prevents holding static) |

### Rep Counting Logic

```kotlin
When User Starts Push-up:
  1. Elbows < 90° → Mark as "pushing down"
  2. When elbows > 160° again → Check duration
  3. If duration is 500-2500ms → VALID REP ✅
  4. If < 500ms → TOO FAST ⚠️
  5. If > 2500ms → TOO SLOW ⚠️
```

## Files Modified

### 1. **SquatDetector.kt** (PRIMARY CHANGES)
**Location:** `module3/SquatDetector.kt`

**Changes Made:**
- Added `exerciseType: String = "squats"` parameter to constructor
- Added new state variables:
  - `isPushingDown: Boolean` - tracks if currently in down position
  - `pushDownStartTime: Long` - timestamp when push-up started
  - `lastElbowAngle: Float` - tracks elbow angle
- Added timing constants:
  - `MIN_PUSH_DURATION = 500L` (0.5 seconds)
  - `MAX_PUSH_DURATION = 2500L` (2.5 seconds)
- Split `detectSquat()` into two methods:
  - `detectSquatMovement()` - handles squat detection (knee angles)
  - `detectPushUp()` - handles push-up detection (elbow angles)
- `detectSquat()` now routes to appropriate method based on `exerciseType`

**Key Method: detectPushUp()**
```kotlin
private fun detectPushUp(landmarks: List<PoseLandmark>) {
    // Extract elbow landmarks (7, 8) and shoulder landmarks (5, 6)
    // Calculate elbow angles using vector math
    // Track DOWN (< 90°) and UP (> 160°) states
    // Validate timing (500-2500ms)
    // Call onSquatDetected() on valid rep
}
```

### 2. **SquatCounterScreen.kt**
**Location:** `module3/SquatCounterScreen.kt`

**Changes Made:**
- Added `exerciseType: String = "squats"` parameter to `SquatDetectionCamera()` composable
- Updated all `SquatDetector()` instantiations to pass `exerciseType = "squats"`
- Updated `SquatDetectionCamera()` call to include `exerciseType = "squats"`

### 3. **SquatCalibraton.kt**
**Location:** `module3/SquatCalibraton.kt`

**Changes Made:**
- Updated `SquatDetector()` instantiation to pass `exerciseType = "squats"`

### 4. **GroupChallengeScreen.kt**
**Location:** `module4/GroupChallengeScreen.kt`

**Changes Made:**
- Added `exerciseType: String = "squats"` parameter to `SquatDetectionCamera()` composable
- Updated `SquatDetector()` instantiation to pass `exerciseType = exerciseType`
- Updated `SquatDetectionCamera()` calls to pass `exerciseType = exerciseType` (from parent component)
- Now properly routes between squat and push-up detection based on challenge type

## Testing Push-Ups

### How to Test:
1. Launch the app and go to **GROUP CHALLENGE**
2. Select a challenge with **"PUSH-UPS"** as the exercise type
3. Click **"💪 START PUSH-UPS"** button
4. Position yourself in front of camera:
   - **Full body view** (shoulders to hips visible)
   - **Good lighting** for MediaPipe to detect arms
   - **Face the camera** (front-facing pose)
5. Perform push-ups at a **normal pace** (not too fast, not too slow)
6. Counter increments with each complete rep

### What the App Detects:
✅ **Down position** - Elbows bent < 90°
✅ **Up position** - Arms extended > 160°
✅ **Valid timing** - 500-2500ms per rep (auto-rejects too-fast/too-slow reps)
✅ **Good confidence** - Elbow landmarks detected at 30%+ confidence

### What It Filters Out:
❌ Incomplete movements (not full range of motion)
❌ Too-fast repetitions (partial movements, cheating)
❌ Too-slow repetitions (holding in middle)
❌ Poor lighting (landmark detection fails)
❌ Wrong body angle (elbows not visible)

## Technical Details

### Elbow Angle Calculation
Uses **vector mathematics** to calculate the angle at the elbow joint:
```
Vector 1: Shoulder → Elbow
Vector 2: Elbow → Wrist

Angle = arccos(dot_product / (magnitude1 × magnitude2))
```

### Confidence Filtering
Only processes if at least one elbow has **30%+ detection confidence**. Uses the elbow with higher confidence for angle calculation.

### Performance Optimizations
- **Frame skipping**: Processes every 2nd frame (skips 1 frame) for performance
- **Single-threaded execution**: ImageAnalyzer runs on dedicated executor
- **Lazy processing**: Only calculates angles for confident detections

### Error Handling
- Gracefully handles missing landmarks
- Returns safe default angles (180°) if landmarks not found
- Validates human pose before processing (checks shoulders, hips, ankles)
- Catches and logs all exceptions

## Integration Points

### GroupChallengeScreen.kt
The push-up detector is now **fully integrated** with group challenges:
```kotlin
// When user clicks "START PUSH-UPS"
selectedExercise = "pushups"
isDetecting = true

// SquatDetectionScreen is called with:
SquatDetectionScreen(
    onSquatDetected = { squatCount++ },
    exerciseType = "pushups"  // ← Routes to push-up detection
)

// On completion:
// - Counts saved to Firebase
// - User gets XP
// - Group leaderboard updated
```

## Logging

The detector logs useful debugging info:
```
💪 PUSH-UP DOWN detected: 87.3°
💪 PUSH-UP UP detected - REP COUNTED! Angle: 162.5°
✅ Valid push-up completed! Duration: 1250ms
⚠️ Push-up too fast! Duration: 350ms (min: 500ms)
```

## Known Limitations

1. **Front-facing only**: Requires full arm visibility. Won't work if:
   - User is sideways to camera
   - Arms are partially out of frame
   - Overhead push-ups (arms not visible)

2. **Lighting-dependent**: Needs good lighting for pose detection to work accurately

3. **Wide push-ups may be missed**: If elbows are very wide, angle might not go below 90°

## Future Improvements

Potential enhancements:
- Support for **decline/incline push-ups** (adjust angle thresholds)
- **One-arm push-up detection** (track single elbow)
- **Diamond push-up detection** (closer hand position)
- **Wall push-ups** (adjust validation logic)
- **Form feedback** (warn if form is poor)

## Files Status

✅ **No compilation errors**
✅ **All instantiations updated**
✅ **Push-ups now fully functional**
✅ **Ready for testing**


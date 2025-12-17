package com.example.fitquest.module3

import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.sqrt

class SquatDetector(
    private val onSquatDetected: () -> Unit,
    private val onPoseDetected: ((Pose) -> Unit)? = null,
    private val exerciseType: String = "squats"  // "squats" or "pushups"
) : ImageAnalysis.Analyzer {

    private val poseDetector: PoseDetector
    private var isSquattingDown = false
    private var isPushingDown = false
    private var lastKneeAngle = 180f
    private var lastElbowAngle = 180f
    private var frameSkip = 0
    private var detectionCount = 0
    private var isClosed = false  // Flag to stop processing after close
    
    // Timing validation
    private var squatDownStartTime: Long = 0L
    private var pushDownStartTime: Long = 0L
    private var lastPoseDetectionTime: Long = 0L
    private var lastMovementTime: Long = System.currentTimeMillis()  // Track last actual movement
    private val MIN_SQUAT_DURATION = 700L  // 0.7 seconds minimum
    private val MAX_SQUAT_DURATION = 3000L // 3 seconds maximum
    private val MIN_PUSH_DURATION = 500L   // 0.5 seconds minimum for push-ups (faster)
    private val MAX_PUSH_DURATION = 2500L  // 2.5 seconds maximum for push-ups
    private val INACTIVITY_TIMEOUT = 15000L  // 15 seconds idle timeout (increased from 5s to allow rest between sets)

    init {
        // Configure ML Kit pose detection with lower threshold for better detection
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        poseDetector = PoseDetection.getClient(options)
        android.util.Log.d("SquatDetector", "PoseDetector initialized")
    }

    override fun analyze(image: ImageProxy) {
        try {
            // Don't process if detector is closed
            if (isClosed) {
                image.close()
                return
            }
            
            // Skip frames for performance (process every other frame)
            frameSkip++
            if (frameSkip < 2) {
                image.close()
                return
            }
            frameSkip = 0

            // Use InputImage directly from ImageProxy instead of converting to bitmap
            // This is more efficient and avoids buffer size issues
            val inputImage = InputImage.fromMediaImage(image.image!!, image.imageInfo.rotationDegrees)
            
            poseDetector.process(inputImage)
                .addOnSuccessListener { pose ->
                    detectionCount++
                    detectSquat(pose)
                    if (detectionCount % 30 == 0) {
                        android.util.Log.d("SquatDetector", "Processed $detectionCount frames")
                    }
                }
                .addOnFailureListener { e ->
                    if (!isClosed) {
                        android.util.Log.e("SquatDetector", "Pose detection error: ${e.message}")
                    }
                }
                .addOnCompleteListener {
                    image.close()
                }
        } catch (e: Exception) {
            if (!isClosed) {
                android.util.Log.e("SquatDetector", "Exception in analyze: ${e.message}", e)
            }
            image.close()
        }
    }

    private fun detectSquat(pose: Pose) {
        try {
            val landmarks = pose.allPoseLandmarks
            
            if (landmarks.isEmpty()) {
                android.util.Log.w("SquatDetector", "No landmarks detected")
                return
            }

            // Update last pose detection time (for tracking continuous pose detection)
            lastPoseDetectionTime = System.currentTimeMillis()

            // Validate that this is a real human body, not just random noise
            if (!isValidHumanPose(landmarks)) {
                android.util.Log.w("SquatDetector", "Invalid pose - not a human body")
                return
            }

            // Pass pose to overlay for visualization
            onPoseDetected?.invoke(pose)

            android.util.Log.d("SquatDetector", "Detected ${landmarks.size} landmarks")

            // Route to appropriate detection algorithm
            when (exerciseType.lowercase()) {
                "pushups" -> detectPushUp(landmarks)
                else -> detectSquatMovement(landmarks)
            }

        } catch (e: Exception) {
            android.util.Log.e("SquatDetector", "Error in detectSquat: ${e.message}", e)
        }
    }

    private fun detectSquatMovement(landmarks: List<PoseLandmark>) {
        // ML Kit landmark positions (COCO pose model):
        // 25 = left knee, 26 = right knee
        // 23 = left hip, 24 = right hip  
        // 27 = left ankle, 28 = right ankle
        
        val leftHip = landmarks.getOrNull(23)
        val leftKnee = landmarks.getOrNull(25)
        val leftAnkle = landmarks.getOrNull(27)
        
        val rightHip = landmarks.getOrNull(24)
        val rightKnee = landmarks.getOrNull(26)
        val rightAnkle = landmarks.getOrNull(28)

        if (leftHip == null || leftKnee == null || leftAnkle == null ||
            rightHip == null || rightKnee == null || rightAnkle == null) {
            android.util.Log.w("SquatDetector", "Missing required landmarks")
            return
        }

        // Check confidence levels
        val leftKneeConfidence = leftKnee.inFrameLikelihood
        val rightKneeConfidence = rightKnee.inFrameLikelihood
        
        android.util.Log.d("SquatDetector", "Left knee confidence: $leftKneeConfidence, Right knee confidence: $rightKneeConfidence")

        // Only process if at least one knee has good confidence
        if (leftKneeConfidence < 0.3f && rightKneeConfidence < 0.3f) {
            android.util.Log.w("SquatDetector", "Confidence too low")
            return
        }

        // Calculate angles
        val leftKneeAngle = if (leftKneeConfidence > 0.3f) {
            calculateAngle(
                leftHip.position.x, leftHip.position.y,
                leftKnee.position.x, leftKnee.position.y,
                leftAnkle.position.x, leftAnkle.position.y
            )
        } else {
            180f
        }
        
        val rightKneeAngle = if (rightKneeConfidence > 0.3f) {
            calculateAngle(
                rightHip.position.x, rightHip.position.y,
                rightKnee.position.x, rightKnee.position.y,
                rightAnkle.position.x, rightAnkle.position.y
            )
        } else {
            180f
        }
        
        // Use the angle with better confidence
        val kneeAngle = when {
            leftKneeConfidence > rightKneeConfidence -> leftKneeAngle
            rightKneeConfidence > leftKneeConfidence -> rightKneeAngle
            else -> (leftKneeAngle + rightKneeAngle) / 2
        }

        // Squat detection thresholds
        val SQUAT_DOWN = 100f  // Going down
        val SQUAT_UP = 140f    // Standing up

        android.util.Log.d("SquatDetector", "Knee angle: ${"%.1f".format(kneeAngle)}°, Down: $isSquattingDown")

        val currentTime = System.currentTimeMillis()

        when {
            kneeAngle < SQUAT_DOWN && !isSquattingDown -> {
                isSquattingDown = true
                squatDownStartTime = currentTime
                android.util.Log.d("SquatDetector", "🔽 Squat DOWN detected: ${"%.1f".format(kneeAngle)}°")
            }
            kneeAngle > SQUAT_UP && isSquattingDown -> {
                // Check if the squat duration is within valid range
                val squatDuration = currentTime - squatDownStartTime
                
                when {
                    squatDuration < MIN_SQUAT_DURATION -> {
                        android.util.Log.d("SquatDetector", "⚠️ Squat too fast! Duration: ${squatDuration}ms (min: ${MIN_SQUAT_DURATION}ms)")
                    }
                    squatDuration > MAX_SQUAT_DURATION -> {
                        android.util.Log.d("SquatDetector", "⚠️ Squat too slow! Duration: ${squatDuration}ms (max: ${MAX_SQUAT_DURATION}ms)")
                    }
                    else -> {
                        // Valid squat rep!
                        android.util.Log.d("SquatDetector", "✅ Valid squat completed! Duration: ${squatDuration}ms")
                        lastMovementTime = currentTime  // Update movement time on valid squat
                        onSquatDetected()
                    }
                }
                isSquattingDown = false
                android.util.Log.d("SquatDetector", "🔼 Squat UP detected - REP COUNTED! Angle: ${"%.1f".format(kneeAngle)}°")
            }
        }

        lastKneeAngle = kneeAngle
    }

    private fun detectPushUp(landmarks: List<PoseLandmark>) {
        // ML Kit landmark positions for push-ups:
        // 7 = left elbow, 8 = right elbow
        // 5 = left shoulder, 6 = right shoulder
        // 9 = left wrist, 10 = right wrist
        
        val leftShoulder = landmarks.getOrNull(5)
        val leftElbow = landmarks.getOrNull(7)
        val leftWrist = landmarks.getOrNull(9)
        
        val rightShoulder = landmarks.getOrNull(6)
        val rightElbow = landmarks.getOrNull(8)
        val rightWrist = landmarks.getOrNull(10)

        if (leftShoulder == null || leftElbow == null || leftWrist == null ||
            rightShoulder == null || rightElbow == null || rightWrist == null) {
            android.util.Log.w("SquatDetector", "Missing required arm landmarks for push-up detection")
            return
        }

        // Check confidence levels
        val leftElbowConfidence = leftElbow.inFrameLikelihood
        val rightElbowConfidence = rightElbow.inFrameLikelihood
        
        android.util.Log.d("SquatDetector", "Left elbow confidence: $leftElbowConfidence, Right elbow confidence: $rightElbowConfidence")

        // Only process if at least one elbow has good confidence
        if (leftElbowConfidence < 0.3f && rightElbowConfidence < 0.3f) {
            android.util.Log.w("SquatDetector", "Arm confidence too low for push-up detection")
            return
        }

        // Calculate elbow angles
        val leftElbowAngle = if (leftElbowConfidence > 0.3f) {
            calculateAngle(
                leftShoulder.position.x, leftShoulder.position.y,
                leftElbow.position.x, leftElbow.position.y,
                leftWrist.position.x, leftWrist.position.y
            )
        } else {
            180f
        }
        
        val rightElbowAngle = if (rightElbowConfidence > 0.3f) {
            calculateAngle(
                rightShoulder.position.x, rightShoulder.position.y,
                rightElbow.position.x, rightElbow.position.y,
                rightWrist.position.x, rightWrist.position.y
            )
        } else {
            180f
        }
        
        // Use the angle with better confidence
        val elbowAngle = when {
            leftElbowConfidence > rightElbowConfidence -> leftElbowAngle
            rightElbowConfidence > leftElbowConfidence -> rightElbowAngle
            else -> (leftElbowAngle + rightElbowAngle) / 2
        }

        // Push-up detection thresholds (LOWERED for realistic range of motion)
        val PUSHUP_DOWN = 100f   // Elbows bent (going down)
        val PUSHUP_UP = 135f     // Arms more extended (realistic lockout, was 160)

        android.util.Log.d("SquatDetector", "Elbow angle: ${"%.1f".format(elbowAngle)}°, Pushing: $isPushingDown")

        val currentTime = System.currentTimeMillis()

        when {
            elbowAngle < PUSHUP_DOWN && !isPushingDown -> {
                isPushingDown = true
                pushDownStartTime = currentTime
                android.util.Log.d("SquatDetector", "💪 PUSH-UP DOWN detected: ${"%.1f".format(elbowAngle)}°")
            }
            elbowAngle > PUSHUP_UP && isPushingDown -> {
                // Check if the push-up duration is within valid range
                val pushDuration = currentTime - pushDownStartTime
                
                when {
                    pushDuration < MIN_PUSH_DURATION -> {
                        android.util.Log.d("SquatDetector", "⚠️ Push-up too fast! Duration: ${pushDuration}ms (min: ${MIN_PUSH_DURATION}ms)")
                    }
                    pushDuration > MAX_PUSH_DURATION -> {
                        android.util.Log.d("SquatDetector", "⚠️ Push-up too slow! Duration: ${pushDuration}ms (max: ${MAX_PUSH_DURATION}ms)")
                    }
                    else -> {
                        // Valid push-up rep!
                        android.util.Log.d("SquatDetector", "✅ Valid push-up completed! Duration: ${pushDuration}ms")
                        lastMovementTime = currentTime  // Update movement time on valid push-up
                        onSquatDetected()
                    }
                }
                isPushingDown = false
                android.util.Log.d("SquatDetector", "💪 PUSH-UP UP detected - REP COUNTED! Angle: ${"%.1f".format(elbowAngle)}°")
            }
        }

        lastElbowAngle = elbowAngle
    }

    private fun calculateAngle(
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        x3: Float, y3: Float
    ): Float {
        return try {
            val vx1 = x1 - x2
            val vy1 = y1 - y2
            val vx2 = x3 - x2
            val vy2 = y3 - y2

            val dotProduct = vx1 * vx2 + vy1 * vy2
            val mag1 = sqrt(vx1 * vx1 + vy1 * vy1)
            val mag2 = sqrt(vx2 * vx2 + vy2 * vy2)

            if (mag1 == 0f || mag2 == 0f) return 180f

            val cosAngle = (dotProduct / (mag1 * mag2)).coerceIn(-1f, 1f)
            val angleRad = Math.acos(cosAngle.toDouble())
            Math.toDegrees(angleRad).toFloat()
        } catch (e: Exception) {
            android.util.Log.e("SquatDetector", "Error calculating angle: ${e.message}")
            180f
        }
    }

    fun close() {
        try {
            isClosed = true  // Set flag FIRST to stop frame processing
            android.util.Log.d("SquatDetector", "Closing detector, stopping frame analysis")
            poseDetector.close()
        } catch (e: Exception) {
            android.util.Log.e("SquatDetector", "Error closing detector", e)
        }
    }

    private fun isValidHumanPose(landmarks: List<PoseLandmark>): Boolean {
        // Check for minimum required body parts with good confidence
        val requiredJoints = listOf(
            23, 24,  // Both hips
            25, 26,  // Both knees
            27, 28   // Both ankles
        )

        var validJointCount = 0
        for (jointIndex in requiredJoints) {
            val landmark = landmarks.getOrNull(jointIndex)
            if (landmark != null && landmark.inFrameLikelihood > 0.4f) {
                validJointCount++
            }
        }

        // Need at least 5 out of 6 leg joints for a valid squat pose
        if (validJointCount < 5) {
            android.util.Log.d("SquatDetector", "Only $validJointCount/6 leg joints detected")
            return false
        }

        // Check for upper body (shoulders)
        val leftShoulder = landmarks.getOrNull(11)
        val rightShoulder = landmarks.getOrNull(12)
        
        if ((leftShoulder == null || leftShoulder.inFrameLikelihood < 0.3f) &&
            (rightShoulder == null || rightShoulder.inFrameLikelihood < 0.3f)) {
            android.util.Log.d("SquatDetector", "No shoulders detected")
            return false
        }

        // Check for head/nose for more accurate human detection
        val nose = landmarks.getOrNull(0)
        if (nose == null || nose.inFrameLikelihood < 0.3f) {
            android.util.Log.d("SquatDetector", "No head/nose detected")
            return false
        }

        // Check that body parts are spatially coherent (not scattered randomly)
        val leftHip = landmarks.getOrNull(23)
        val rightHip = landmarks.getOrNull(24)
        val leftKnee = landmarks.getOrNull(25)
        val rightKnee = landmarks.getOrNull(26)

        if (leftHip != null && leftKnee != null) {
            val hipKneeDistance = calculateDistance(
                leftHip.position.x, leftHip.position.y,
                leftKnee.position.x, leftKnee.position.y
            )
            // Hip and knee should be reasonably close (within realistic human proportions)
            if (hipKneeDistance > 500f) {
                android.util.Log.d("SquatDetector", "Body parts too scattered: hip-knee distance = $hipKneeDistance")
                return false
            }
        }

        android.util.Log.d("SquatDetector", "Valid human pose detected with $validJointCount/6 leg joints")
        return true
    }

    private fun calculateDistance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy)
    }

    // Check if user has been inactive for too long (no squat movement detected)
    fun isInactive(): Boolean {
        val timeSinceLastMovement = System.currentTimeMillis() - lastMovementTime
        val timeSinceLastPose = System.currentTimeMillis() - lastPoseDetectionTime
        
        // User is inactive if either:
        // 1. No valid squat movement for 5+ seconds, OR
        // 2. No pose detection at all for 5+ seconds
        val isInactiveFromMovement = timeSinceLastMovement > INACTIVITY_TIMEOUT
        val isInactiveFromPose = timeSinceLastPose > INACTIVITY_TIMEOUT && lastPoseDetectionTime != 0L
        
        val inactive = isInactiveFromMovement || isInactiveFromPose
        
        if (inactive) {
            android.util.Log.d("SquatDetector", "User inactive - Movement: ${timeSinceLastMovement}ms, Pose: ${timeSinceLastPose}ms")
        }
        
        return inactive
    }
}

// Extension function to convert ImageProxy to Bitmap
fun ImageProxy.toBitmap(): Bitmap? {
    return try {
        val planes = this.planes
        val buffer = planes[0].buffer
        buffer.rewind()
        val width = this.width
        val height = this.height

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val data = ByteArray(buffer.remaining())
        buffer.get(data)
        bitmap.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(data))
        bitmap
    } catch (e: Exception) {
        android.util.Log.e("SquatDetector", "Error converting ImageProxy to Bitmap: ${e.message}")
        null
    }
}

fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
    if (degrees == 0) return bitmap
    
    return try {
        val matrix = android.graphics.Matrix()
        matrix.postRotate(degrees.toFloat())
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (e: Exception) {
        android.util.Log.w("SquatDetector", "Error rotating bitmap: ${e.message}")
        bitmap
    }
}

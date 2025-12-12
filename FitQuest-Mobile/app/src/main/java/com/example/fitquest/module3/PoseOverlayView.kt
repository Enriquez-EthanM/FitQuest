package com.example.fitquest.module3

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.max
import kotlin.math.min

class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var pose: Pose? = null
    private var cameraWidth: Int = 1
    private var cameraHeight: Int = 1
    private var scaleX: Float = 1f
    private var scaleY: Float = 1f

    private val landmarkPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
        isAntiAlias = true
        strokeWidth = 8f
    }

    private val connectionPaint = Paint().apply {
        color = Color.CYAN
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeWidth = 4f
    }

    private val confidencePaint = Paint().apply {
        color = Color.YELLOW
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeWidth = 2f
    }

    // Pose connections (COCO model)
    private val poseConnections = listOf(
        // Head
        Pair(0, 1), Pair(1, 2), Pair(2, 3), Pair(3, 4), // Face outline
        Pair(1, 5), Pair(5, 7), Pair(7, 9), // Left arm
        Pair(1, 6), Pair(6, 8), Pair(8, 10), // Right arm
        Pair(5, 11), // Left shoulder to hip
        Pair(6, 12), // Right shoulder to hip
        Pair(11, 13), Pair(13, 15), // Left leg
        Pair(12, 14), Pair(14, 16), // Right leg
        Pair(11, 12) // Hip connection
    )

    fun updatePose(newPose: Pose) {
        pose = newPose
        invalidate()
    }

    fun setCameraFrameSize(width: Int, height: Int) {
        cameraWidth = width
        cameraHeight = height
        updateScaleFactors()
    }

    private fun updateScaleFactors() {
        scaleX = width.toFloat() / cameraWidth
        scaleY = height.toFloat() / cameraHeight
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateScaleFactors()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val currentPose = pose ?: return
        val landmarks = currentPose.allPoseLandmarks

        if (landmarks.isEmpty()) return

        // Draw connections first (so they appear behind joints)
        for ((start, end) in poseConnections) {
            val startLandmark = landmarks.getOrNull(start) ?: continue
            val endLandmark = landmarks.getOrNull(end) ?: continue

            // Only draw if both landmarks have decent confidence
            if (startLandmark.inFrameLikelihood < 0.3f || endLandmark.inFrameLikelihood < 0.3f) {
                continue
            }

            // Mirror X coordinate for front camera
            val startX = (cameraWidth - startLandmark.position.x) * scaleX
            val startY = startLandmark.position.y * scaleY
            val endX = (cameraWidth - endLandmark.position.x) * scaleX
            val endY = endLandmark.position.y * scaleY

            canvas.drawLine(startX, startY, endX, endY, connectionPaint)
        }

        // Draw landmarks
        for ((index, landmark) in landmarks.withIndex()) {
            // Skip low confidence landmarks
            if (landmark.inFrameLikelihood < 0.3f) {
                continue
            }

            // Mirror X coordinate for front camera
            val x = (cameraWidth - landmark.position.x) * scaleX
            val y = landmark.position.y * scaleY

            // Draw joint circle
            canvas.drawCircle(x, y, 8f, landmarkPaint)

            // Draw confidence ring
            val confidenceRadius = 12f * landmark.inFrameLikelihood
            canvas.drawCircle(x, y, confidenceRadius, confidencePaint)
        }

        // Draw key joint labels
        drawJointLabels(canvas, landmarks)
    }

    private fun drawJointLabels(canvas: Canvas, landmarks: List<PoseLandmark>) {
        val labelPaint = Paint().apply {
            color = Color.WHITE
            textSize = 32f
            isAntiAlias = true
        }

        val keyJoints = mapOf(
            25 to "LK", // Left knee
            26 to "RK", // Right knee
            23 to "LH", // Left hip
            24 to "RH", // Right hip
            11 to "LS", // Left shoulder
            12 to "RS" // Right shoulder
        )

        for ((index, label) in keyJoints) {
            val landmark = landmarks.getOrNull(index) ?: continue
            if (landmark.inFrameLikelihood < 0.3f) continue

            // Mirror X coordinate for front camera
            val x = (cameraWidth - landmark.position.x) * scaleX
            val y = landmark.position.y * scaleY

            canvas.drawText(label, x + 12f, y - 12f, labelPaint)
        }
    }
}

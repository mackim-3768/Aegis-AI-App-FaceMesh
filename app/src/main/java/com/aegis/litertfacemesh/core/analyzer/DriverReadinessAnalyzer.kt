package com.aegis.litertfacemesh.core.analyzer

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.aegis.litertfacemesh.core.driverreadiness.DriverReadinessEngine
import com.aegis.litertfacemesh.core.driverreadiness.DriverReadinessState
import com.aegis.litertfacemesh.core.driverreadiness.FaceMeshFrame
import com.aegis.litertfacemesh.core.driverreadiness.Point3
import com.aegis.litertfacemesh.core.ml.LiteRtFaceLandmarker
import com.aegis.litertfacemesh.core.util.ImageProxyToBitmapConverter
import com.aegis.litertfacemesh.core.util.rotate
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import java.util.concurrent.atomic.AtomicBoolean

class DriverReadinessAnalyzer(
  private val faceLandmarker: LiteRtFaceLandmarker,
  private val driverEngine: DriverReadinessEngine,
  private val onDriverState: (DriverReadinessState) -> Unit,
) : ImageAnalysis.Analyzer {

  private val converter = ImageProxyToBitmapConverter()
  private val isProcessing = AtomicBoolean(false)

  override fun analyze(image: ImageProxy) {
    if (!isProcessing.compareAndSet(false, true)) {
      image.close()
      return
    }

    try {
      val nowMs = image.imageInfo.timestamp / 1_000_000L
      val bitmap = converter.toBitmap(image) ?: return
      val rotated = bitmap.rotate(image.imageInfo.rotationDegrees)

      val faceResult: FaceLandmarkerResult? = try {
        faceLandmarker.detect(rotated)
      } catch (_: Throwable) {
        null
      }

      val frame = faceResult?.toFaceMeshFrame()
      val driverState = driverEngine.process(nowMs, frame)
      onDriverState(driverState)
    } finally {
      image.close()
      isProcessing.set(false)
    }
  }
}

private fun FaceLandmarkerResult.toFaceMeshFrame(): FaceMeshFrame? {
  val faces = faceLandmarks()
  if (faces.isEmpty()) return null

  val points = faces.first().map { lm ->
    Point3(
      x = lm.x(),
      y = lm.y(),
      z = lm.z(),
    )
  }

  val matrix = facialTransformationMatrixes().orElse(null)?.firstOrNull()

  return FaceMeshFrame(
    points = points,
    transformMatrix = matrix,
  )
}

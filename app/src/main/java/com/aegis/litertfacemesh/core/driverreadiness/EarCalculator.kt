package com.aegis.litertfacemesh.core.driverreadiness

import kotlin.math.sqrt

data class EarResult(
  val left: Float? = null,
  val right: Float? = null,
  val avg: Float? = null,
)

class EarCalculator {

  fun compute(points: List<Point3>?): EarResult {
    val p = points?.takeIf { it.size >= 468 } ?: return EarResult()

    val left = earFor(
      p = p,
      p1 = 33,
      p2 = 160,
      p3 = 158,
      p4 = 133,
      p5 = 153,
      p6 = 144,
    )

    val right = earFor(
      p = p,
      p1 = 362,
      p2 = 385,
      p3 = 387,
      p4 = 263,
      p5 = 373,
      p6 = 380,
    )

    val avg = average(left, right)
    return EarResult(left = left, right = right, avg = avg)
  }

  private fun earFor(
    p: List<Point3>,
    p1: Int,
    p2: Int,
    p3: Int,
    p4: Int,
    p5: Int,
    p6: Int,
  ): Float? {
    val w = dist(p[p1], p[p4]).takeIf { it > 0f } ?: return null
    val h1 = dist(p[p2], p[p6])
    val h2 = dist(p[p3], p[p5])
    return (h1 + h2) / (2f * w)
  }

  private fun average(a: Float?, b: Float?): Float? {
    return if (a != null && b != null) (a + b) / 2f else null
  }

  private fun dist(a: Point3, b: Point3): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return sqrt(dx * dx + dy * dy)
  }
}

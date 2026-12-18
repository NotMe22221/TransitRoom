package app.transitroom.core

/**
 * Independent brute-force reference used only by tests: counts grid cells (midpoint rule)
 * that lie inside both discs. Shares no code with [DiscOverlap].
 */
object NumericReference {
    fun overlapArea(r1: Double, r2: Double, d: Double, cellsPerSide: Int = 1500): Double {
        // Disc 1 at the origin, disc 2 at (d, 0). Integrate over disc 2's bounding box.
        val h = 2.0 * r2 / cellsPerSide
        var inside = 0L
        for (ix in 0 until cellsPerSide) {
            val x = d - r2 + (ix + 0.5) * h
            for (iy in 0 until cellsPerSide) {
                val y = -r2 + (iy + 0.5) * h
                val inDisc2 = (x - d) * (x - d) + y * y <= r2 * r2
                val inDisc1 = x * x + y * y <= r1 * r1
                if (inDisc1 && inDisc2) inside++
            }
        }
        return inside * h * h
    }
}

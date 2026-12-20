package id.cegahku.app.domain

import id.cegahku.app.data.model.Gender
import id.cegahku.app.data.model.GrowthRecord
import kotlin.math.roundToInt

enum class GrowthStatus(val label: String, val friendly: String) {
    SesuaiUmur("Sesuai umur", "Tinggi anak sesuai umur"),
    PerluDipantau("Perlu dipantau", "Tinggi anak perlu dipantau"),
    PerluPerhatian("Perlu perhatian", "Tinggi anak di bawah garis normal"),
}

/**
 * Menghitung z-score panjang/tinggi badan menurut umur (0-24 bulan).
 *
 * PERHATIAN: untuk prototipe, median dan SD di bawah adalah PERKIRAAN dari standar WHO
 * yang diinterpolasi antar titik. Sebelum dipakai sungguhan, ganti dengan tabel LMS WHO
 * lengkap per bulan (length/height-for-age, laki-laki dan perempuan).
 */
object WhoGrowthCalculator {

    private val boysMedian = mapOf(
        0 to 49.9, 1 to 54.7, 2 to 58.4, 3 to 61.4, 4 to 63.9, 5 to 65.9, 6 to 67.6,
        7 to 69.2, 8 to 70.6, 9 to 72.0, 10 to 73.3, 11 to 74.5, 12 to 75.7,
        13 to 76.9, 14 to 78.0, 15 to 79.1, 16 to 80.2, 17 to 81.2, 18 to 82.3,
        19 to 83.2, 20 to 84.2, 21 to 85.1, 22 to 86.0, 23 to 86.9, 24 to 87.8,
    )
    private val boysSd = mapOf(0 to 1.9, 6 to 2.15, 12 to 2.35, 18 to 2.7, 24 to 3.05)
    private val girlsMedian = mapOf(0 to 49.1, 6 to 65.7, 12 to 74.0, 18 to 80.7, 24 to 86.4)
    private val girlsSd = mapOf(0 to 1.85, 6 to 2.25, 12 to 2.55, 18 to 2.9, 24 to 3.2)

    private fun interpolate(points: Map<Int, Double>, month: Int): Double {
        val m = month.coerceIn(0, 24)
        points[m]?.let { return it }
        val keys = points.keys.sorted()
        val lo = keys.last { it < m }
        val hi = keys.first { it > m }
        val t = (m - lo).toDouble() / (hi - lo)
        return points.getValue(lo) + t * (points.getValue(hi) - points.getValue(lo))
    }

    fun heightForAgeZ(gender: Gender, ageMonths: Int, heightCm: Double): Double {
        val median = if (gender == Gender.LakiLaki) interpolate(boysMedian, ageMonths) else interpolate(girlsMedian, ageMonths)
        val sd = if (gender == Gender.LakiLaki) interpolate(boysSd, ageMonths) else interpolate(girlsSd, ageMonths)
        return ((heightCm - median) / sd * 10).roundToInt() / 10.0
    }

    /** Batas aplikasi: di bawah -2 SD = stunting (perlu perhatian), -2 sampai -1 = dipantau. */
    fun status(z: Double): GrowthStatus = when {
        z < -2.0 -> GrowthStatus.PerluPerhatian
        z < -1.0 -> GrowthStatus.PerluDipantau
        else -> GrowthStatus.SesuaiUmur
    }

    /** Peringatan jika z-score turun dua bulan berturut-turut. */
    fun isSlowing(records: List<GrowthRecord>): Boolean {
        if (records.size < 3) return false
        val (a, b, c) = records.takeLast(3).map { it.zHeightForAge }
        return b < a && c < b
    }
}

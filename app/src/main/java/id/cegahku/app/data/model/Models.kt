package id.cegahku.app.data.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

enum class Gender { LakiLaki, Perempuan }

data class Mother(
    val name: String,
    val heightCm: Int,
    val lilaCm: Double,
)

data class Child(
    val name: String,
    val gender: Gender,
    val birthWeightKg: Double,
    val birthLengthCm: Double,
    val gestationWeeks: Int,
)

/** Satu kali pengukuran bulanan. zHeightForAge dihitung oleh WhoGrowthCalculator. */
data class GrowthRecord(
    val ageMonths: Int,
    val weightKg: Double,
    val heightCm: Double,
    val zHeightForAge: Double,
)

data class HealthWorker(
    val id: String,
    val name: String,
    val role: String,
    val initials: String,
    val online: Boolean,
)

data class Message(
    val fromMe: Boolean,
    val text: String,
    val time: String,
)

enum class ConsultationStatus(val label: String) {
    Menunggu("Menunggu balasan"),
    Dibalas("Sudah dibalas"),
    Selesai("Selesai"),
}

class Consultation(
    val id: String,
    val worker: HealthWorker,
    val topic: String,
    val messages: SnapshotStateList<Message>,
    status: ConsultationStatus,
) {
    /** Disimpan sebagai state supaya layar ikut berubah saat status berganti. */
    var status by mutableStateOf(status)
}

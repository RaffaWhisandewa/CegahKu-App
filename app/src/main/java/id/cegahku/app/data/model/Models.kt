package id.cegahku.app.data.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

enum class Gender { LakiLaki, Perempuan }

enum class MotherPhase(val label: String) { Hamil("Hamil"), Nifas("Nifas"), Menyusui("Menyusui") }

/** Data ibu diisi dan diperbarui oleh tenaga kesehatan. Ibu hanya bisa melihat. */
data class Mother(
    val name: String,
    val heightCm: Int,
    val lilaCm: Double,
    val phase: MotherPhase = MotherPhase.Menyusui,
    val hbGdl: Double? = null,
    val diseases: List<String> = emptyList(),
    val risks: List<String> = emptyList(),
    val recordedBy: String = "",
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

/** Tingkat jawaban pada cek gejala dan asupan. Nilai keyakinan (cf) dipakai sistem pendukung keputusan di sisi tenaga kesehatan. */
enum class AnswerLevel(val label: String, val cf: Double) {
    Tidak("Tidak", 0.0),
    Kadang("Kadang", 0.4),
    Ya("Ya", 1.0),
}

data class CheckQuestion(val id: String, val group: String, val text: String)

/** Rekomendasi yang dikirim tenaga kesehatan setelah meninjau hasil. Pasien tidak menerima skor atau kategori risiko. */
data class Recommendation(
    val title: String,
    val text: String,
    val byName: String,
    val byRole: String,
    val date: String,
)

enum class ConsultationStatus(val label: String) {
    Ditinjau("Menunggu tinjauan nakes"),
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
    val answers: Map<String, AnswerLevel> = emptyMap(),
    recommendation: Recommendation? = null,
) {
    /** Disimpan sebagai state supaya layar ikut berubah saat status berganti. */
    var status by mutableStateOf(status)
    var recommendation by mutableStateOf(recommendation)

    /** Chat terkunci sampai tenaga kesehatan mengirim rekomendasi. */
    val locked: Boolean get() = status == ConsultationStatus.Ditinjau
}

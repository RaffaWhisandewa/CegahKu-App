package id.cegahku.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import id.cegahku.app.data.model.Child
import id.cegahku.app.data.model.Consultation
import id.cegahku.app.data.model.ConsultationStatus
import id.cegahku.app.data.model.Gender
import id.cegahku.app.data.model.GrowthRecord
import id.cegahku.app.data.model.HealthWorker
import id.cegahku.app.data.model.Message
import id.cegahku.app.data.model.Mother
import id.cegahku.app.domain.WhoGrowthCalculator
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Data contoh untuk prototipe (fiktif). Nanti diganti repository yang membaca Room dan Firestore.
 */
object DemoRepository {

    val mother = Mother(name = "Siti Rahmawati", heightCm = 147, lilaCm = 23.5)
    val child = Child(name = "Raka", gender = Gender.LakiLaki, birthWeightKg = 2.4, birthLengthCm = 46.5, gestationWeeks = 37)

    val growth = mutableStateListOf<GrowthRecord>().apply {
        listOf(9 to (8.1 to 68.4), 10 to (8.3 to 69.3), 11 to (8.4 to 70.0), 12 to (8.6 to 70.6), 13 to (8.7 to 71.1), 14 to (8.8 to 71.5))
            .forEach { (age, wh) -> add(record(age, wh.first, wh.second)) }
    }

    var shareDataInConsultation by mutableStateOf(true)

    val workers = listOf(
        HealthWorker("dok-1", "dr. Ratna Prameswari", "Dokter spesialis anak", "RP", online = true),
        HealthWorker("dok-2", "Bidan Sri Lestari", "Bidan puskesmas", "SL", online = true),
        HealthWorker("dok-3", "Nur Hidayah, S.Gz", "Ahli gizi", "NH", online = false),
    )

    val consultations = mutableStateListOf(
        Consultation(
            id = "k-101",
            worker = workers[0],
            topic = "Tinggi Raka tidak naik",
            messages = mutableStateListOf(
                Message(true, "Selamat pagi dok. Tinggi Raka di aplikasi merah dan tidak naik dua bulan ini. Dia susah makan sayur.", "07.48"),
            ),
            status = ConsultationStatus.Menunggu,
        ),
        Consultation(
            id = "k-090",
            worker = workers[1],
            topic = "Jadwal imunisasi",
            messages = mutableStateListOf(
                Message(true, "Bu bidan, imunisasi campak Raka kapan ya?", "Senin"),
                Message(false, "Usia 9 bulan, Bu. Kalau belum, datang ke posyandu bulan ini ya.", "Senin"),
            ),
            status = ConsultationStatus.Selesai,
        ),
    )

    private fun record(age: Int, weight: Double, height: Double) =
        GrowthRecord(age, weight, height, WhoGrowthCalculator.heightForAgeZ(child.gender, age, height))

    fun latest(): GrowthRecord = growth.last()

    fun addGrowth(weightKg: Double, heightCm: Double) {
        growth.add(record(latest().ageMonths + 1, weightKg, heightCm))
    }

    fun findConsultation(id: String): Consultation? = consultations.firstOrNull { it.id == id }

    fun sendMessage(consultationId: String, text: String) {
        val c = findConsultation(consultationId) ?: return
        c.messages.add(Message(true, text, LocalTime.now().format(DateTimeFormatter.ofPattern("HH.mm"))))
        c.status = ConsultationStatus.Menunggu
    }

    /** Memulai konsultasi baru dengan tenaga kesehatan, atau membuka yang masih berjalan. */
    fun startConsultation(worker: HealthWorker): String {
        consultations.firstOrNull { it.worker.id == worker.id && it.status != ConsultationStatus.Selesai }?.let { return it.id }
        val id = "k-" + System.currentTimeMillis()
        consultations.add(0, Consultation(id, worker, "Konsultasi baru", mutableStateListOf(), ConsultationStatus.Menunggu))
        return id
    }
}

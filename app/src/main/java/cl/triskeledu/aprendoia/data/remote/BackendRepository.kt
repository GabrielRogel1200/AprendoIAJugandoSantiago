package cl.triskeledu.aprendoia.data.remote

import android.content.Context
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** El servidor es configurable: 10.0.2.2:8090 en emulador; 127.0.0.1:8090 en teléfono físico usando adb reverse. */
class BackendRepository(private val context: Context) {
    companion object {
        const val DEFAULT_URL = "http://10.0.2.2:8090/"
        private const val PREFS = "ep4_backend_settings"
        private const val KEY_URL = "base_url"

        fun savedUrl(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL

        fun saveUrl(context: Context, address: String) {
            val normalized = normalize(address)
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_URL, normalized).apply()
        }

        fun normalize(address: String): String {
            val trimmed = address.trim().trimEnd('/')
            require(trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                "La dirección debe empezar con http:// o https://"
            }
            val uri = try { java.net.URI(trimmed + "/") } catch (e: Exception) { null }
            require(uri != null && !uri.host.isNullOrBlank() && (uri.port == -1 || uri.port in 1..65535)) { "Dirección del servidor inválida" }
            return trimmed + "/"
        }
    }

    private fun api(): BackendApi {
        val base = normalize(savedUrl(context))
        return Retrofit.Builder().baseUrl(base).addConverterFactory(GsonConverterFactory.create())
            .build().create(BackendApi::class.java)
    }

    /** Envía selfie JPEG al microservicio de fotos a través de API Gateway.
     * El servidor valida formato y tamaño (máximo 5 MB). No valida la identidad.
     */
    suspend fun uploadPhoto(userId: Long, pointId: Long, bitmap: Bitmap): PhotoUploadResponse {
        require(userId > 0 && pointId > 0) { "Identificador de jugador o punto inválido" }
        val output = ByteArrayOutputStream()
        check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) { "No se pudo comprimir la fotografía" }
        val bytes = output.toByteArray()
        require(bytes.isNotEmpty() && bytes.size <= 5 * 1024 * 1024) { "La fotografía supera los 5 MB" }
        val body = bytes.toRequestBody("image/jpeg".toMediaType())
        val part = MultipartBody.Part.createFormData("file", "selfie_${System.currentTimeMillis()}.jpg", body)
        return api().uploadPhoto(userId, pointId, part)
    }

    /** Operaciones reales de Puntajes / Notificaciones a través del mismo Gateway. */
    suspend fun registerQrScore(playerId: Long, pointCode: String, awardedPoints: Int): ServerScoreResult {
        require(playerId > 0 && pointCode.isNotBlank() && awardedPoints in 0..100)
        return api().registerQrScore(ServerScoreRequest(playerId.toString(), pointCode, awardedPoints))
    }

    suspend fun listPlayerScores(playerId: Long): List<ServerScoreRecord> =
        api().getPlayerScores(playerId.toString())

    suspend fun listNotifications(playerId: Long): List<ServerNotificationRecord> =
        api().getNotifications(playerId.toString())

    suspend fun notifyQrDiscovered(playerId: Long, pointTitle: String): ServerNotificationRecord =
        api().createNotification(ServerNotificationRequest(
            playerId.toString(), "QR registrado en el servidor", "Descubriste: $pointTitle"
        ))

    suspend fun listPoints() = api().getPoints()
    suspend fun addPoint(data: ServerPointInput) = api().createPoint(data)
    suspend fun changePoint(id: Long, data: ServerPointInput) = api().updatePoint(id, data)
    suspend fun removePoint(id: Long) {
        val response = api().deletePoint(id)
        if (!response.isSuccessful) throw IllegalStateException("Servidor HTTP ${response.code()}")
    }
}

package cl.triskeledu.aprendoia.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Query
import okhttp3.MultipartBody

/** Contrato de datos real del microservicio Spring Boot de la Etapa 02. */
data class ServerPoint(
    val id: Long,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val qrPayload: String,
    val points: Int
)

data class ServerPointInput(
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val qrPayload: String,
    val points: Int
)

/** Metadatos guardados por fotografias-service tras recibir el archivo. */
data class PhotoUploadResponse(
    val id: Long,
    val usuarioId: Long,
    val puntoId: Long,
    val filename: String,
    val contentType: String,
    val bytes: Long
)

/** Los puntajes del servidor son independientes del historial local Room. */
data class ServerScoreRequest(val playerId: String, val pointCode: String, val points: Int)
data class ServerScoreResult(val alreadyScanned: Boolean, val awardedPoints: Int)
data class ServerScoreRecord(val id: Long, val playerId: String, val pointCode: String, val awardedPoints: Int)

data class ServerNotificationRequest(val recipientId: String, val title: String, val message: String)
data class ServerNotificationRecord(val id: Long, val recipientId: String, val title: String, val message: String)

interface BackendApi {
    @POST("api/v1/scores/scan")
    suspend fun registerQrScore(@Body data: ServerScoreRequest): ServerScoreResult

    @GET("api/v1/scores/{playerId}")
    suspend fun getPlayerScores(@Path("playerId") playerId: String): List<ServerScoreRecord>

    @GET("api/v1/notifications/{recipientId}")
    suspend fun getNotifications(@Path("recipientId") recipientId: String): List<ServerNotificationRecord>

    @POST("api/v1/notifications")
    suspend fun createNotification(@Body data: ServerNotificationRequest): ServerNotificationRecord


    @Multipart
    @POST("api/v1/photos")
    suspend fun uploadPhoto(
        @Query("usuarioId") userId: Long,
        @Query("puntoId") pointId: Long,
        @Part file: MultipartBody.Part
    ): PhotoUploadResponse

    @GET("api/v1/points") suspend fun getPoints(): List<ServerPoint>
    @POST("api/v1/points") suspend fun createPoint(@Body data: ServerPointInput): ServerPoint
    @PUT("api/v1/points/{id}") suspend fun updatePoint(@Path("id") id: Long, @Body data: ServerPointInput): ServerPoint
    @DELETE("api/v1/points/{id}") suspend fun deletePoint(@Path("id") id: Long): Response<Unit>
}

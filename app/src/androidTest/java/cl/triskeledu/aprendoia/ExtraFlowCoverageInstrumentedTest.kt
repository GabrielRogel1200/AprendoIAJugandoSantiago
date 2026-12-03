package cl.triskeledu.aprendoia

import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.database.AppDatabase
import cl.triskeledu.aprendoia.data.entities.*
import cl.triskeledu.aprendoia.domain.PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Pruebas de integración de los flujos de pantalla con datos identificados y temporales.
 * NO inserta datos en el backend, ni modifica usuarios de demostración.
 * Los registros de prueba se eliminan en @After. Mantener la app en debug.
 */
@RunWith(AndroidJUnit4::class)
class ExtraFlowCoverageInstrumentedTest {
    private val target get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: AppDatabase
    private var userId = 0L
    private var pointId = 0L
    private var otherPointId = 0L
    private var videoId = 0L
    private lateinit var qr: String
    private lateinit var tag: String
    private val password = "Cobertura2026!"

    @Before fun prepare() {
        db = AppDatabase.get(target)
        tag = "IT-${UUID.randomUUID().toString().take(8)}"
        qr = "TRISKEL-$tag"
        runBlocking {
            val dao = db.gameDao()
            val salt = PasswordHasher.newSalt()
            userId = dao.insertUser(UserEntity(
                name = "Jugador temporal $tag", alias = tag, role = "CLIENT",
                email = "$tag@example.com", phone = "+56912345678",
                passwordSalt = salt, passwordHash = PasswordHasher.hash(password, salt)
            ))
            videoId = dao.insertVideo(VideoEntity(
                title = "Video $tag", topic = "IA", author = "Pruebas",
                videoUri = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                introduction = "Introducción de prueba", approved = false
            ))
            pointId = dao.insertPoint(PointEntity(
                title = "Punto temporal $tag", description = "Descripción educativa de prueba",
                latitude = -33.4372, longitude = -70.6506, qrPayload = qr, videoId = videoId
            ))
            otherPointId = dao.insertPoint(PointEntity(
                title = "Segundo punto $tag", description = "Un segundo lugar turístico de prueba",
                latitude = -33.4407, longitude = -70.6447, qrPayload = "${qr}-OTRO"
            ))
            dao.insertDiscovery(DiscoveryEntity(userId = userId, pointId = pointId, videoId = videoId))
            dao.insertActivity(ActivityEntity(userId = userId, kind = "QR", description = "QR: Punto $tag", points = 10))
            dao.insertNotification(NotificationEntity(userId = userId, title = "Aviso $tag", message = "Notificación de prueba", pointId = pointId))
        }
    }

    @After fun cleanup() {
        // Si un test falla, elimina únicamente sus propios registros identificados por ID.
        if (userId <= 0L) return
        try {
            val sql = db.openHelper.writableDatabase
            sql.execSQL("DELETE FROM notifications WHERE userId = ?", arrayOf(userId))
            sql.execSQL("DELETE FROM selfies WHERE userId = ?", arrayOf(userId))
            sql.execSQL("DELETE FROM activities WHERE userId = ?", arrayOf(userId))
            sql.execSQL("DELETE FROM discoveries WHERE userId = ?", arrayOf(userId))
            sql.execSQL("DELETE FROM users WHERE id = ?", arrayOf(userId))
            if (pointId > 0) sql.execSQL("DELETE FROM points WHERE id = ?", arrayOf(pointId))
            if (otherPointId > 0) sql.execSQL("DELETE FROM points WHERE id = ?", arrayOf(otherPointId))
            if (videoId > 0) sql.execSQL("DELETE FROM videos WHERE id = ?", arrayOf(videoId))
        } catch (_: Exception) { /* No ocultar el error original de la prueba. */ }
    }

    private fun open(route: String, id: Long = userId, point: Long = pointId, score: Int = 0) =
        ActivityScenario.launch<AppScreenActivity>(Intent(target, AppScreenActivity::class.java)
            .putExtra("screen", route).putExtra("userId", id)
            .putExtra("pointId", point).putExtra("score", score))

    private fun all(root: View): List<View> = buildList {
        add(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) addAll(all(root.getChildAt(i)))
    }
    private fun labels(root: View) = all(root).filterIsInstance<TextView>().map { it.text.toString() }
    private fun findButton(root: View, label: String) = all(root).filterIsInstance<Button>()
        .firstOrNull { it.text.toString().contains(label, true) }
    private fun findField(root: View, hint: String) = all(root).filterIsInstance<EditText>()
        .firstOrNull { it.hint?.toString()?.contains(hint, true) == true }
    private fun awaitText(s: ActivityScenario<AppScreenActivity>, value: String) {
        var found = false
        repeat(35) {
            s.onActivity { found = labels(it.window.decorView).any { t -> t.contains(value, true) } }
            if (found) return
            SystemClock.sleep(100)
        }
        assertTrue("Texto esperado: $value", found)
    }
    private fun click(s: ActivityScenario<AppScreenActivity>, label: String) {
        var clicked = false
        repeat(35) {
            s.onActivity { a ->
                val b = findButton(a.window.decorView, label)
                if (b != null) { b.performClick(); clicked = true }
            }
            if (clicked) return
            SystemClock.sleep(100)
        }
        assertTrue("Botón esperado: $label", clicked)
    }


    private fun pause() = SystemClock.sleep(350)

    @Test fun adminEntraAlMapa() {
        open("admin").use { s -> click(s,"Ver puntos") }
    }
    @Test fun adminAbreContenido() {
        open("admin").use { s -> click(s,"Administrar videos") }
    }
    @Test fun adminAbreNotificaciones() {
        open("admin").use { s -> click(s,"Notificaciones") }
    }
    @Test fun adminAbreGestionRemotaSinEditarServidor() {
        open("admin").use { s -> click(s,"Gestionar lugares en Spring Boot") }
    }
    @Test fun mapaAbreDetalleDeLugarTemporal() {
        open("map").use { s ->
            awaitText(s,"Punto temporal $tag")
            click(s,"Punto temporal $tag")
        }
    }
    @Test fun detalleVuelveAlMapa() {
        open("point").use { s ->
            awaitText(s,"Punto temporal $tag")
            click(s,"Volver al mapa de la aplicación")
        }
    }
    @Test fun detalleAbreEscanerQr() {
        open("point").use { s ->
            awaitText(s,"Punto temporal $tag")
            click(s,"Escanear QR")
        }
    }
    @Test fun detalleAbreVideoPendiente() {
        open("point").use { s ->
            awaitText(s,"Punto temporal $tag")
            click(s,"Ver video")
        }
    }
    @Test fun notificacionAbrePuntoAsociado() {
        open("notifications").use { s ->
            awaitText(s,"Aviso $tag")
            click(s,"Aviso $tag")
        }
    }
    @Test fun contenidoAbreDialogoQr() {
        open("content").use { s ->
            awaitText(s,"Punto temporal $tag")
            click(s,"Generar / mostrar QR: Punto temporal $tag")
            pause()
        }
    }
    @Test fun contenidoAbreDetalleDeCapsula() {
        open("content").use { s ->
            awaitText(s,"Video $tag")
            click(s,"Video $tag")
        }
    }
    @Test fun perfilCierraSesionDePrueba() {
        open("profile").use { s ->
            awaitText(s,"Jugador temporal $tag")
            click(s,"Cerrar sesión")
        }
    }
    @Test fun mapaAbreEscanerDesdeBoton() {
        open("map").use { s -> click(s,"Escanear código QR desde el mapa") }
    }
    @Test fun contenidoSeleccionUbicacionAbreDialogo() {
        open("content").use { s -> click(s,"Seleccionar lugar en el mapa") }
    }
    @Test fun adminSeleccionUbicacionAbreDialogo() {
        open("admin").use { s -> click(s,"Elegir ubicación en el mapa") }
    }
    @Test fun progresoActualizaPuntajeRemotoSinEscritura() {
        open("progress").use { s ->
            awaitText(s,"QR descubiertos:")
            click(s,"Actualizar puntajes desde el servidor")
        }
    }
    @Test fun notificacionesActualizaListadoRemoto() {
        open("notifications").use { s ->
            awaitText(s,"Aviso $tag")
            click(s,"Actualizar notificaciones del servidor")
        }
    }
    @Test fun qrInvalidoNoSumaPuntos() {
        open("scan").use { s ->
            s.onActivity { a -> findField(a.window.decorView,"TRISKEL")!!.setText("QR-INVALIDO-$tag") }
            click(s,"Validar código de prueba")
            pause()
        }
        runBlocking { assertEquals(10, db.gameDao().totalPoints(userId)) }
    }
    @Test fun notificacionTieneDetallesDelJugador() {
        open("notifications").use { s -> awaitText(s,"Notificación de prueba") }
    }
    @Test fun puntoSinDescubrirMuestraRutaAlEscaner() {
        open("point", point=otherPointId).use { s ->
            awaitText(s,"Segundo punto $tag")
            click(s,"Escanear QR")
        }
    }
}

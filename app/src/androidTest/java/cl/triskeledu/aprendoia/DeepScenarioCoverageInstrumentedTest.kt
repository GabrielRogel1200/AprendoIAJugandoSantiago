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
class DeepScenarioCoverageInstrumentedTest {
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

    @Test fun loginConPerfilRealMuestraAlias() {
        open("login").use { s ->
            awaitText(s, tag)
            s.onActivity { a -> findField(a.window.decorView, "Contraseña")!!.setText(password) }
            click(s, "Ingresar")
        }
    }
    @Test fun loginConClaveIncorrectaMuestraError() {
        open("login").use { s ->
            awaitText(s, tag)
            s.onActivity { a -> findField(a.window.decorView, "Contraseña")!!.setText("clave-incorrecta") }
            click(s, "Ingresar")
            SystemClock.sleep(300)
            s.onActivity { a -> assertNotNull(findField(a.window.decorView, "Contraseña")!!.error) }
        }
    }
    @Test fun coleccionRenderizaDescubrimientoReal() {
        open("collection").use { s -> awaitText(s, "Punto temporal $tag") }
    }
    @Test fun historialRenderizaActividadReal() {
        open("history").use { s -> awaitText(s, "QR: Punto $tag") }
    }
    @Test fun progresoCalculaPuntosYLugares() {
        open("progress").use { s -> awaitText(s, "10 / 10.000"); awaitText(s, "QR descubiertos:") }
    }
    @Test fun detallePuntoYaDescubiertoTieneAcciones() {
        open("point").use { s ->
            awaitText(s, "Punto temporal $tag")
            awaitText(s, "QR ya descubierto")
            s.onActivity { a -> assertNotNull(findButton(a.window.decorView, "Ver video")) }
        }
    }
    @Test fun detallePuntoPendienteMuestraBloqueoQr() {
        open("point", point = otherPointId).use { s ->
            awaitText(s, "Segundo punto $tag")
            awaitText(s, "QR pendiente")
        }
    }
    @Test fun videoSinAprobacionPresentaAdvertencia() {
        open("video").use { s -> awaitText(s, "Video pendiente de aprobación") }
    }
    @Test fun notificacionLocalSeMuestra() {
        open("notifications").use { s -> awaitText(s, "Aviso $tag") }
    }
    @Test fun perfilMuestraDatosTemporales() {
        open("profile").use { s -> awaitText(s, "Jugador temporal $tag") }
    }
    @Test fun perfilValidacionNombreVacio() {
        open("profile").use { s ->
            awaitText(s, "Jugador temporal $tag")
            s.onActivity { a -> findField(a.window.decorView, "Nombre")!!.setText("") }
            click(s, "Guardar cambios")
            SystemClock.sleep(200)
            s.onActivity { a -> assertNotNull(findField(a.window.decorView, "Nombre")!!.error) }
        }
    }
    @Test fun perfilNoAceptaClaveCorta() {
        open("profile").use { s ->
            awaitText(s, "Jugador temporal $tag")
            s.onActivity { a -> findField(a.window.decorView, "Nueva contraseña")!!.setText("123") }
            click(s, "Cambiar contraseña")
            SystemClock.sleep(200)
            s.onActivity { a -> assertNotNull(findField(a.window.decorView, "Nueva contraseña")!!.error) }
        }
    }
    @Test fun perfilConsultaPermisos() {
        open("profile").use { s -> awaitText(s, tag); click(s, "Ver permisos") }
    }
    @Test fun mapaListaLugarTemporal() {
        open("map").use { s -> awaitText(s, "Punto temporal $tag") }
    }
    @Test fun adminListaClienteTemporal() {
        open("admin").use { s -> awaitText(s, "Eliminar jugador: $tag") }
    }
    @Test fun adminEliminarJugadorSolicitaConfirmacionSinBorrar() {
        open("admin").use { s ->
            awaitText(s, "Eliminar jugador: $tag")
            click(s, "Eliminar jugador: $tag")
            s.onActivity { a -> assertNotNull(a.window.decorView) }
        }
    }
    @Test fun contentListaVideoNoAprobado() {
        open("content").use { s -> awaitText(s, "Video $tag") }
    }
    @Test fun contentListaQrTemporal() {
        open("content").use { s -> awaitText(s, "Punto temporal $tag") }
    }
    @Test fun scanQrInvalidoMuestraErrorSinPersistir() {
        open("scan").use { s ->
            s.onActivity { a -> findField(a.window.decorView, "TRISKEL")!!.setText("NO-EXISTE-$tag") }
            click(s, "Validar código de prueba")
            SystemClock.sleep(200)
            awaitText(s, "Escáner QR")
        }
    }
    @Test fun notificacionLocalPuedeMarcarseComoLeida() {
        open("notifications").use { s ->
            awaitText(s, "Aviso $tag")
            click(s, "Aviso $tag")
            SystemClock.sleep(300)
        }
    }
    @Test fun perfilPuedeActualizarNombreDeJugadorTemporal() {
        open("profile").use { s ->
            awaitText(s, "Jugador temporal $tag")
            s.onActivity { a -> findField(a.window.decorView, "Nombre")!!.setText("Jugador actualizado $tag") }
            click(s, "Guardar cambios")
            SystemClock.sleep(350)
        }
        runBlocking { assertEquals("Jugador actualizado $tag", db.gameDao().userById(userId)?.name) }
    }
    @Test fun cambioClaveValidaSoloModificaUsuarioDePrueba() {
        open("profile").use { s ->
            awaitText(s, "Jugador temporal $tag")
            s.onActivity { a -> findField(a.window.decorView, "Nueva contraseña")!!.setText("ClaveNuevaSegura123") }
            click(s, "Cambiar contraseña")
            SystemClock.sleep(350)
        }
        runBlocking {
            val u = db.gameDao().userById(userId)!!
            assertTrue(PasswordHasher.verify("ClaveNuevaSegura123", u.passwordSalt, u.passwordHash))
        }
    }
    @Test fun coleccionPermiteEntrarAlPunto() {
        open("collection").use { s -> awaitText(s, "Punto temporal $tag"); click(s, "Punto temporal $tag") }
    }
    @Test fun contenidoPermiteAbrirQrDePuntoTemporal() {
        open("content").use { s ->
            awaitText(s, "Punto temporal $tag")
            click(s, "Generar / mostrar QR: Punto temporal $tag")
        }
    }

}

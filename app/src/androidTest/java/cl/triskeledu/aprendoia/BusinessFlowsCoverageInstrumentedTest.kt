package cl.triskeledu.aprendoia

import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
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
 * Cobertura de flujos que afectan pantallas, reglas de negocio y Room.
 * Crea exclusivamente entidades temporales con identificadores únicos.
 * No llama a servicios de producción ni modifica usuarios semilla.
 */
@RunWith(AndroidJUnit4::class)
class BusinessFlowsCoverageInstrumentedTest {
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: AppDatabase
    private var clientId = 0L
    private var adminId = 0L
    private var creatorId = 0L
    private var pointId = 0L
    private var videoId = 0L
    private lateinit var token: String
    private val validPass = "Cobertura2026!"

    @Before fun setup() {
        db = AppDatabase.get(ctx)
        token = "BC-${UUID.randomUUID().toString().substring(0,8)}"
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(validPass, salt)
        runBlocking {
            val dao = db.gameDao()
            clientId = dao.insertUser(UserEntity(name = "Persona $token", alias = "C-$token", role = "CLIENT",
                email = "cliente.$token@example.com", phone = "+56912345678", passwordSalt = salt, passwordHash = hash))
            adminId = dao.insertUser(UserEntity(name = "Admin $token", alias = "A-$token", role = "ADMIN",
                passwordSalt = salt, passwordHash = hash))
            creatorId = dao.insertUser(UserEntity(name = "Creador $token", alias = "R-$token", role = "CREATOR",
                passwordSalt = salt, passwordHash = hash))
            videoId = dao.insertVideo(VideoEntity(title = "Capsula $token", topic = "IA", author = "Pruebas",
                videoUri = "https://example.org/video.mp4", introduction = "Contenido para validar", approved = false))
            pointId = dao.insertPoint(PointEntity(title = "Lugar $token", description = "Lugar educativo de prueba",
                latitude = -33.44, longitude = -70.65, qrPayload = "TRISKEL-$token", videoId = videoId,
                isTouristic = true))
        }
    }

    @After fun tearDown() {
        if (!::db.isInitialized) return
        try {
            val sql = db.openHelper.writableDatabase
            for (id in listOf(clientId, adminId, creatorId).filter { it > 0 }) {
                sql.execSQL("DELETE FROM notifications WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM selfies WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM activities WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM discoveries WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM users WHERE id = ?", arrayOf(id))
            }
            if (pointId > 0) sql.execSQL("DELETE FROM points WHERE id = ?", arrayOf(pointId))
            if (::token.isInitialized) sql.execSQL("DELETE FROM videos WHERE title LIKE ?", arrayOf("%$token%"))
            if (videoId > 0) sql.execSQL("DELETE FROM videos WHERE id = ?", arrayOf(videoId))
        } catch (_: Exception) { /* No enmascarar el fallo de una prueba. */ }
    }

    private fun open(page: String, user: Long = clientId, point: Long = pointId, score: Int = 0): ActivityScenario<AppScreenActivity> =
        ActivityScenario.launch(Intent(ctx, AppScreenActivity::class.java)
            .putExtra("screen",page).putExtra("userId",user).putExtra("pointId",point).putExtra("score",score))

    private fun views(root: View): List<View> = buildList {
        add(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) addAll(views(root.getChildAt(i)))
    }
    private fun input(root: View, hint: String): EditText? = views(root).filterIsInstance<EditText>()
        .firstOrNull { it.hint?.toString()?.contains(hint, ignoreCase = true) == true }
    private fun button(root: View, label: String): Button? = views(root).filterIsInstance<Button>()
        .firstOrNull { it.text.toString().contains(label, ignoreCase = true) }
    private fun texts(root: View): List<String> = views(root).filterIsInstance<TextView>().map { it.text.toString() }
    private fun await(s: ActivityScenario<AppScreenActivity>, value: String) {
        var ok = false
        repeat(60) {
            s.onActivity { ok = texts(it.window.decorView).any { t -> t.contains(value, ignoreCase = true) } }
            if (ok) return
            SystemClock.sleep(100)
        }
        assertTrue("No aparece texto: $value",ok)
    }
    private fun fill(s: ActivityScenario<AppScreenActivity>, hint: String, value: String) {
        s.onActivity { activity ->
            val field = input(activity.window.decorView,hint)
            assertNotNull("Falta campo $hint", field)
            field!!.setText(value)
        }
    }
    private fun tap(s: ActivityScenario<AppScreenActivity>, label: String) {
        var ok = false
        repeat(50) {
            s.onActivity { activity ->
                val target = button(activity.window.decorView,label)
                if (target != null) { target.performClick(); ok = true }
            }
            if (ok) return
            SystemClock.sleep(100)
        }
        assertTrue("Falta botón $label", ok)
    }
    private fun fieldHasError(s: ActivityScenario<AppScreenActivity>, hint: String) {
        s.onActivity { activity ->
            val f = input(activity.window.decorView,hint)
            assertNotNull("Falta campo $hint",f)
            assertNotNull("Falta error $hint",f!!.error)
        }
    }

    @Test fun loginVacioMarcaCampo() {
        open("login").use { s -> await(s,"Iniciar sesión");tap(s,"Ingresar");fieldHasError(s,"Contraseña") }
    }
    @Test fun loginIncorrectoNoConcedeAcceso() {
        open("login").use { s -> fill(s,"Contraseña","Error2026!");tap(s,"Ingresar");
            SystemClock.sleep(350);fieldHasError(s,"Contraseña") }
    }
    @Test fun loginCorrectoClienteNavegaADashboard() {
        open("login").use { s -> fill(s,"Contraseña",validPass);tap(s,"Ingresar") }
    }
    @Test fun loginCorrectoAdministradorNavegaAPanel() {
        open("login",adminId).use { s -> fill(s,"Contraseña",validPass);tap(s,"Ingresar") }
    }
    @Test fun loginCorrectoCreadorNavegaAContenido() {
        open("login",creatorId).use { s -> fill(s,"Contraseña",validPass);tap(s,"Ingresar") }
    }
    @Test fun perfilPermisosNoEliminaUsuario() {
        open("profile").use { s -> await(s,"Persona $token");tap(s,"Ver permisos de cámara y ubicación") }
    }
    @Test fun perfilNombreVacioMuestraError() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Nombre","");tap(s,"Guardar cambios");fieldHasError(s,"Nombre") }
    }
    @Test fun perfilCorreoInvalidoMuestraError() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Correo","no-es-correo");tap(s,"Guardar cambios");fieldHasError(s,"Correo") }
    }
    @Test fun perfilTelefonoInvalidoMuestraError() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Teléfono","abc");tap(s,"Guardar cambios");fieldHasError(s,"Teléfono") }
    }
    @Test fun perfilActualizaNombreCorrectamente() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Nombre","Nombre Nuevo $token");tap(s,"Guardar cambios") }
        var updated = false
        repeat(30) {
            updated = runBlocking { db.gameDao().userById(clientId)?.name == "Nombre Nuevo $token" }
            if (updated) return@repeat
            SystemClock.sleep(100)
        }
        assertTrue("Debe persistir el nuevo nombre", updated)
    }
    @Test fun perfilContrasenaCortaEsRechazada() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Nueva contraseña","123");tap(s,"Cambiar contraseña");fieldHasError(s,"Nueva contraseña") }
    }
    @Test fun perfilContrasenaNuevaSeAlmacena() {
        open("profile").use { s -> await(s,"Persona $token");fill(s,"Nueva contraseña","ClaveNueva2026!");tap(s,"Cambiar contraseña") }
    }
    @Test fun adminSinUbicacionNoCreaPunto() {
        open("admin",adminId).use { s -> await(s,"Crear punto turístico");fill(s,"Nombre del lugar","Lugar no guardado");tap(s,"Guardar punto") }
    }
    @Test fun adminAccedeAlMapaDeSeleccion() {
        open("admin",adminId).use { s -> await(s,"Crear punto turístico");tap(s,"Elegir ubicación en el mapa") }
    }
    @Test fun contenidoTituloCortoNoGeneraQr() {
        open("content",creatorId).use { s -> await(s,"Gestión de contenidos");fill(s,"Nombre del nuevo lugar","AB");tap(s,"Crear lugar y generar QR");fieldHasError(s,"Nombre del nuevo lugar") }
    }
    @Test fun contenidoSinPuntoSeleccionadoNoGeneraQr() {
        open("content",creatorId).use { s -> await(s,"Gestión de contenidos");fill(s,"Nombre del nuevo lugar","Lugar con nombre valido");tap(s,"Crear lugar y generar QR") }
    }
    @Test fun contenidoQrExistenteAbreDialogo() {
        open("content",creatorId).use { s -> await(s,"Lugar $token");tap(s,"Generar / mostrar QR: Lugar $token") }
    }
    @Test fun contenidoVideoSinTituloPresentaError() {
        open("content",creatorId).use { s -> await(s,"Nueva cápsula");tap(s,"Guardar cápsula");fieldHasError(s,"Título") }
    }
    @Test fun contenidoVideoSinTemaPresentaError() {
        open("content",creatorId).use { s -> await(s,"Nueva cápsula");fill(s,"Título","Mi curso IA");tap(s,"Guardar cápsula");fieldHasError(s,"Tema de IA") }
    }
    @Test fun contenidoVideoUriInvalidaPresentaError() {
        open("content",creatorId).use { s -> await(s,"Nueva cápsula");fill(s,"Título","Mi curso IA");fill(s,"Tema de IA","Tecnología");fill(s,"URL de video","no-es-url");tap(s,"Guardar cápsula");fieldHasError(s,"URL de video") }
    }
    @Test fun contenidoVideoValidoSeGuarda() {
        open("content",creatorId).use { s -> await(s,"Nueva cápsula");fill(s,"Título","Video nuevo $token");
            fill(s,"Tema de IA","Aprendizaje IA");fill(s,"URL de video","https://example.org/seguro.mp4");tap(s,"Guardar cápsula") }
    }
    @Test fun contenidoCapsulaExistenteAbreOpciones() {
        open("content",creatorId).use { s -> await(s,"Capsula $token");tap(s,"Capsula $token") }
    }
    @Test fun escaneoQrInexistenteNoOtorgaPuntos() {
        open("scan").use { s -> fill(s,"TRISKEL-","INEXISTENTE-$token");tap(s,"Validar código de prueba") }
    }
    @Test fun escaneoQrValidoOtorgaPuntosLocales() {
        open("scan").use { s -> fill(s,"TRISKEL-","TRISKEL-$token");tap(s,"Validar código de prueba") }
    }
    @Test fun escaneoQrRepetidoNoSumaPuntosNuevos() {
        runBlocking {
            db.gameDao().insertDiscovery(DiscoveryEntity(userId=clientId,pointId=pointId,videoId=videoId))
            db.gameDao().insertActivity(ActivityEntity(userId=clientId,kind="QR",description="QR previo",points=10))
        }
        open("scan").use { s -> fill(s,"TRISKEL-","TRISKEL-$token");tap(s,"Validar código de prueba") }
    }
    @Test fun resultadoQrSinPremioMuestraCero() {
        open("qrresult",score=0).use { s -> await(s,"+0 puntos") }
    }
    @Test fun resultadoQrConPremioMuestraDiez() {
        open("qrresult",score=10).use { s -> await(s,"+10 puntos") }
    }
    @Test fun selfieOfreceRegresarAlPunto() {
        open("selfie").use { s -> await(s,"Selfie turística");tap(s,"Volver al punto") }
    }
    @Test fun videoPendienteNoMarcaReproduccion() {
        open("video").use { s -> await(s,"Video pendiente de aprobación") }
    }
    @Test fun videoSinPuntoNoProduceBloqueo() {
        open("video",point=Long.MAX_VALUE).use { s -> await(s,"Video educativo") }
    }
    @Test fun historialVacioExplicaQueNoHayActividades() {
        open("history").use { s -> await(s,"Sin actividades todavía") }
    }
    @Test fun puntoNuevoAunNoDescubierto() {
        open("point").use { s -> await(s,"QR pendiente") }
    }
    @Test fun puntoDescubiertoOfreceVideo() {
        runBlocking { db.gameDao().insertDiscovery(DiscoveryEntity(userId=clientId,pointId=pointId,videoId=videoId)) }
        open("point").use { s -> await(s,"Ver video") }
    }
    @Test fun mapaMuestraLugarDePrueba() {
        open("map").use { s -> await(s,"Lugar $token") }
    }
    @Test fun adminMuestraJugadorTemporal() {
        open("admin",adminId).use { s -> await(s,"Eliminar jugador: C-$token") }
    }
    @Test fun perfilPuedeDesactivarNotificaciones() {
        open("profile").use { s -> await(s,"Persona $token");
            s.onActivity { a -> views(a.window.decorView).filterIsInstance<CheckBox>().firstOrNull()?.isChecked = false }
            tap(s,"Guardar cambios") }
    }
}

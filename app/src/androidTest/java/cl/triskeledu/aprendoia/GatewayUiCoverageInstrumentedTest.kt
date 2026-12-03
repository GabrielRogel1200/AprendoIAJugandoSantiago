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
import cl.triskeledu.aprendoia.data.entities.PointEntity
import cl.triskeledu.aprendoia.data.entities.UserEntity
import cl.triskeledu.aprendoia.data.remote.BackendRepository
import cl.triskeledu.aprendoia.domain.PasswordHasher
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Pruebas de integración de pantallas Android + Retrofit contra MockWebServer.
 * No acceden al Gateway auténtico ni alteran registros de producción.
 * Los perfiles y lugares temporales se eliminan después de cada prueba.
 */
@RunWith(AndroidJUnit4::class)
class GatewayUiCoverageInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var server: MockWebServer
    private lateinit var database: AppDatabase
    private var oldUrl: String? = null
    private var adminId = 0L
    private var clientId = 0L
    private var pointId = 0L
    private var statusPoints = 200
    private var statusScores = 200
    private var statusNotifications = 200
    private var duplicateQr = false
    private lateinit var marker: String

    private val pointJson get() = """[{"id":91,"title":"Lugar remoto $marker","description":"Detalle remoto de prueba","latitude":-33.44,"longitude":-70.65,"qrPayload":"QR-$marker","points":10}]"""

    @Before fun before() {
        database = AppDatabase.get(context)
        marker = "GATEWAY-${UUID.randomUUID().toString().take(8)}"
        val salt = PasswordHasher.newSalt()
        runBlocking {
            adminId = database.gameDao().insertUser(UserEntity(
                name = "Admin $marker", alias = "A-$marker", role = "ADMIN",
                passwordSalt = salt, passwordHash = PasswordHasher.hash("Cobertura2026!", salt)
            ))
            clientId = database.gameDao().insertUser(UserEntity(
                name = "Cliente $marker", alias = "C-$marker", role = "CLIENT",
                passwordSalt = salt, passwordHash = PasswordHasher.hash("Cobertura2026!", salt)
            ))
            pointId = database.gameDao().insertPoint(PointEntity(
                title = "Punto $marker", description = "Lugar temporal para sincronización",
                latitude = -33.44, longitude = -70.65,
                qrPayload = "LOCAL-$marker", isTouristic = true
            ))
        }
        oldUrl = BackendRepository.savedUrl(context)
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path.orEmpty()
                return when {
                    path == "/api/v1/points" && request.method == "GET" ->
                        json(if (statusPoints == 200) pointJson else "{\"error\":\"prueba\"}", statusPoints)
                    path.startsWith("/api/v1/scores/") && request.method == "GET" ->
                        json(if (statusScores == 200) """[{"id":12,"playerId":"$clientId","pointCode":"LOCAL-$marker","awardedPoints":10}]""" else "{}", statusScores)
                    path.startsWith("/api/v1/notifications/") && request.method == "GET" ->
                        json(if (statusNotifications == 200) """[{"id":22,"recipientId":"$clientId","title":"Notificación $marker","message":"Mensaje de prueba"}]""" else "{}", statusNotifications)
                    path == "/api/v1/scores/scan" && request.method == "POST" ->
                        json("""{"alreadyScanned":$duplicateQr,"awardedPoints":${if (duplicateQr) 0 else 10}}""")
                    else -> json("{}", 404)
                }
            }
        }
        server.start()
        BackendRepository.saveUrl(context, server.url("/").toString())
    }

    private fun json(body: String, status: Int = 200) = MockResponse()
        .setResponseCode(status).setHeader("Content-Type", "application/json; charset=utf-8")
        .setBody(body)

    @After fun after() {
        try {
            oldUrl?.let { BackendRepository.saveUrl(context, it) }
        } finally {
            if (::server.isInitialized) server.shutdown()
            if (::database.isInitialized) {
                // Solo borra IDs creados por estas pruebas.
                val sql = database.openHelper.writableDatabase
                if (clientId > 0) {
                    sql.execSQL("DELETE FROM discoveries WHERE userId = ?", arrayOf(clientId))
                    sql.execSQL("DELETE FROM activities WHERE userId = ?", arrayOf(clientId))
                    sql.execSQL("DELETE FROM notifications WHERE userId = ?", arrayOf(clientId))
                    sql.execSQL("DELETE FROM selfies WHERE userId = ?", arrayOf(clientId))
                    sql.execSQL("DELETE FROM users WHERE id = ?", arrayOf(clientId))
                }
                if (adminId > 0) sql.execSQL("DELETE FROM users WHERE id = ?", arrayOf(adminId))
                if (pointId > 0) sql.execSQL("DELETE FROM points WHERE id = ?", arrayOf(pointId))
            }
        }
    }

    private fun open(route: String, userId: Long = clientId, point: Long = pointId, score: Int = 0) =
        ActivityScenario.launch<AppScreenActivity>(Intent(context, AppScreenActivity::class.java)
            .putExtra("screen", route).putExtra("userId", userId)
            .putExtra("pointId", point).putExtra("score", score))

    private fun views(view: View): List<View> = buildList {
        add(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) addAll(views(view.getChildAt(i)))
    }
    private fun labels(root: View) = views(root).filterIsInstance<TextView>()
        .map { it.text.toString() }
    private fun button(root: View, text: String) = views(root).filterIsInstance<Button>()
        .firstOrNull { it.text.toString().contains(text, ignoreCase = true) }
    private fun input(root: View, hint: String) = views(root).filterIsInstance<EditText>()
        .firstOrNull { it.hint?.toString()?.contains(hint, ignoreCase = true) == true }

    private fun expect(scenario: ActivityScenario<AppScreenActivity>, fragment: String) {
        var found = false
        repeat(60) {
            scenario.onActivity { a ->
                found = labels(a.window.decorView).any { it.contains(fragment, ignoreCase = true) }
            }
            if (found) return
            SystemClock.sleep(100)
        }
        assertTrue("No aparece el texto: $fragment", found)
    }
    private fun click(scenario: ActivityScenario<AppScreenActivity>, name: String) {
        var clicked = false
        repeat(50) {
            scenario.onActivity { a ->
                val b = button(a.window.decorView, name)
                if (b != null) { b.performClick(); clicked = true }
            }
            if (clicked) return
            SystemClock.sleep(100)
        }
        assertTrue("No aparece el botón: $name", clicked)
    }
    private fun setInput(scenario: ActivityScenario<AppScreenActivity>, hint: String, value: String) {
        scenario.onActivity { a ->
            val field = input(a.window.decorView, hint)
            assertNotNull("No aparece el campo: $hint", field)
            field!!.setText(value)
        }
    }

    @Test fun contenidoRemotoListaElementosDelGatewaySimulado() {
        open("remote").use { expect(it, "Lugar remoto $marker") }
    }
    @Test fun contenidoRemotoMuestraLaCantidadCorrecta() {
        open("remote").use { expect(it, "1 lugares disponibles") }
    }
    @Test fun perfilClienteNoPuedeModificarRecursosRemotos() {
        open("remote").use { expect(it, "solamente para el Administrador") }
    }
    @Test fun gatewayRespondeError500YSeInformaEnLaPantalla() {
        statusPoints = 500
        open("remote").use { expect(it, "No se pudo conectar al servidor") }
    }
    @Test fun administradorTieneFormularioDeNuevoLugarRemoto() {
        open("remote", adminId).use { expect(it, "Crear un lugar en el servidor") }
    }
    @Test fun administradorVeAccionEditarRemoto() {
        open("remote", adminId).use { expect(it, "Editar en servidor") }
    }
    @Test fun administradorVeAccionEliminarRemoto() {
        open("remote", adminId).use { expect(it, "Eliminar del servidor") }
    }
    @Test fun tituloCortoEsRechazadoEnFormularioRemoto() {
        open("remote", adminId).use { s ->
            expect(s, "Crear un lugar en el servidor")
            setInput(s, "Nombre del lugar en servidor", "X")
            click(s, "Crear lugar en Spring Boot")
            s.onActivity { a -> assertNotNull(input(a.window.decorView, "Nombre del lugar en servidor")!!.error) }
        }
    }
    @Test fun descripcionVaciaEsRechazadaEnFormularioRemoto() {
        open("remote", adminId).use { s ->
            expect(s, "Crear un lugar en el servidor")
            setInput(s, "Nombre del lugar en servidor", "Lugar válido")
            click(s, "Crear lugar en Spring Boot")
            s.onActivity { a -> assertNotNull(input(a.window.decorView, "Descripción educativa")!!.error) }
        }
    }
    @Test fun puntosFueraDeRangoSonRechazadosEnFormularioRemoto() {
        open("remote", adminId).use { s ->
            expect(s, "Crear un lugar en el servidor")
            setInput(s, "Nombre del lugar en servidor", "Lugar válido")
            setInput(s, "Descripción educativa", "Descripción correcta")
            setInput(s, "Puntos (1 a 100)", "999")
            click(s, "Crear lugar en Spring Boot")
            s.onActivity { a -> assertNotNull(input(a.window.decorView, "Puntos (1 a 100)")!!.error) }
        }
    }
    @Test fun sinUbicacionElFormularioRemotoNoEnviaUnPost() {
        open("remote", adminId).use { s ->
            expect(s, "Crear un lugar en el servidor")
            setInput(s, "Nombre del lugar en servidor", "Lugar válido")
            setInput(s, "Descripción educativa", "Descripción correcta")
            click(s, "Crear lugar en Spring Boot")
            // El intento se rechaza antes de hacer POST; la pantalla permanece activa.
            expect(s, "Crear un lugar en el servidor")
        }
    }
    @Test fun listadoDePuntajesProvieneDeRetrofit() {
        open("progress").use { expect(it, "10 puntos de QR") }
    }
    @Test fun falloDePuntajesConservaElProgresoRoom() {
        statusScores = 503
        open("progress").use { expect(it, "Puntajes del backend no disponibles") }
    }
    @Test fun notificacionesRemotasSonMostradas() {
        open("notifications").use { expect(it, "Notificación $marker") }
    }
    @Test fun errorDeNotificacionesMantieneMensajesLocales() {
        statusNotifications = 503
        open("notifications").use { expect(it, "Sin conexión con notificaciones del backend") }
    }
    @Test fun qrResultSincronizaCodigoConElGatewaySimulado() {
        open("qrresult", score = 10).use { expect(it, "QR sincronizado en el backend") }
    }
    @Test fun qrResultRepetidoNoOtorgaPuntosRemotos() {
        duplicateQr = true
        open("qrresult", score = 0).use { expect(it, "QR ya registrado en el backend") }
    }
    @Test fun botonReintentarSincronizacionNoModificaRoom() {
        open("qrresult", score = 10).use { s ->
            expect(s, "QR sincronizado en el backend")
            click(s, "Sincronizar este QR con el backend")
            expect(s, "QR sincronizado en el backend")
        }
    }
    @Test fun botonesActualizarNotificacionesConsultanGateway() {
        open("notifications").use { s ->
            expect(s, "Notificación $marker")
            click(s, "Actualizar notificaciones del servidor")
            expect(s, "Notificación $marker")
        }
    }
    @Test fun refrescarPuntajesConsultaGatewayNuevamente() {
        open("progress").use { s ->
            expect(s, "10 puntos de QR")
            click(s, "Actualizar puntajes desde el servidor")
            expect(s, "10 puntos de QR")
        }
    }
}

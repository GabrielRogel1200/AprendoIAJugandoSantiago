package cl.triskeledu.aprendoia

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.database.AppDatabase
import cl.triskeledu.aprendoia.data.entities.*
import cl.triskeledu.aprendoia.data.repository.AppActions
import cl.triskeledu.aprendoia.data.repository.GameRepository
import cl.triskeledu.aprendoia.data.repository.ScanResult
import cl.triskeledu.aprendoia.domain.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de integración reales Android/Room, sobre una BD exclusivamente en memoria. */
@RunWith(AndroidJUnit4::class)
class RoomRepositoryCoverageInstrumentedTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: GameRepository
    private lateinit var actions: AppActions

    @Before fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries().build()
        repo = GameRepository(db)
        actions = AppActions(db)
    }

    @After fun teardown() { db.close() }

    private suspend fun user(role: String = "CLIENT", alias: String = "player"): Long {
        val salt = PasswordHasher.newSalt()
        return db.gameDao().insertUser(UserEntity(name = "Jugador de prueba", alias = alias,
            role = role, passwordSalt = salt, passwordHash = PasswordHasher.hash("clave1234", salt)))
    }

    private suspend fun point(payload: String = "QR-TEST", title: String = "Lugar"): Long =
        db.gameDao().insertPoint(PointEntity(title = title, description = "Descripción",
            latitude = -33.4, longitude = -70.6, qrPayload = payload))

    @Test fun baseVaciaTieneCeroUsuariosYPuntos() = runBlocking {
        assertEquals(0, db.gameDao().countUsers())
        assertEquals(0, db.gameDao().totalPoints(1))
        assertTrue(repo.users().first().isEmpty())
        assertTrue(repo.points().first().isEmpty())
    }

    @Test fun cuentasInicialesSeCreanUnaSolaVez() = runBlocking {
        db.seedInitialAccounts()
        assertEquals(2, db.gameDao().countUsers())
        db.seedInitialAccounts()
        assertEquals(2, db.gameDao().countUsers())
        assertEquals("ADMIN", db.gameDao().userByAlias("Admin")?.role)
        assertEquals("CREATOR", db.gameDao().userByAlias("GenCont")?.role)
    }

    @Test fun lugaresDemostracionSeCreanSinDuplicados() = runBlocking {
        db.seedDemoPoints()
        assertEquals(4, repo.points().first().size)
        db.seedDemoPoints()
        assertEquals(4, repo.points().first().size)
        assertNotNull(db.gameDao().pointByQr("TRISKEL-PLAZA-ARMAS"))
    }

    @Test fun registroRechazaDatosInvalidos() = runBlocking {
        val result = repo.register("A", "x", "invalido", "12", "123", null, "default")
        assertTrue(result.isFailure)
        assertEquals(0, db.gameDao().countUsers())
    }

    @Test fun registroValidoGuardaUsuarioYHasheaClave() = runBlocking {
        val result = repo.register("  Test  ", "nuevo", "nuevo@example.cl", "987654321", "clave1234", null, "default")
        assertTrue(result.isSuccess)
        val saved = db.gameDao().userByAlias("nuevo")
        assertNotNull(saved)
        assertEquals("Test", saved!!.name)
        assertNotEquals("clave1234", saved.passwordHash)
        assertTrue(PasswordHasher.verify("clave1234", saved.passwordSalt, saved.passwordHash))
    }

    @Test fun loginValidoDevuelveJugador() = runBlocking {
        val id = user()
        assertEquals(id, repo.login("player", "clave1234")?.id)
    }

    @Test fun loginClaveIncorrectaSeRechaza() = runBlocking {
        user()
        assertNull(repo.login("player", "mala"))
    }

    @Test fun loginAliasInexistenteSeRechaza() = runBlocking {
        assertNull(repo.login("desconocido", "clave1234"))
    }

    @Test fun qrDeUsuarioInexistenteSeRechaza() = runBlocking {
        point()
        assertEquals(ScanResult.Unauthorized, repo.scanQr(999, "QR-TEST"))
    }

    @Test fun qrDeAdministradorSeRechaza() = runBlocking {
        val id = user("ADMIN")
        point()
        assertEquals(ScanResult.Unauthorized, repo.scanQr(id, "QR-TEST"))
    }

    @Test fun qrDesconocidoNoOtorgaPuntos() = runBlocking {
        val id = user()
        assertEquals(ScanResult.InvalidQr, repo.scanQr(id, "INEXISTENTE"))
        assertEquals(0, db.gameDao().totalPoints(id))
    }

    @Test fun primerQrOtorgaDiezPuntos() = runBlocking {
        val id = user()
        point()
        val result = repo.scanQr(id, "QR-TEST")
        assertTrue(result is ScanResult.Awarded)
        assertEquals(10, (result as ScanResult.Awarded).points)
        assertEquals(10, db.gameDao().totalPoints(id))
        assertEquals(1, repo.discoveries(id).first().size)
        assertEquals(1, repo.history(id).first().size)
    }

    @Test fun qrRepetidoNoOtorgaMasPuntos() = runBlocking {
        val id = user()
        point()
        repo.scanQr(id, "QR-TEST")
        assertTrue(repo.scanQr(id, "QR-TEST") is ScanResult.AlreadyFound)
        assertEquals(10, repo.score(id).first())
    }

    @Test fun jugadoresDiferentesPuedenDescubrirMismoQr() = runBlocking {
        val first = user(alias = "uno")
        val second = user(alias = "dos")
        point()
        assertTrue(repo.scanQr(first, "QR-TEST") is ScanResult.Awarded)
        assertTrue(repo.scanQr(second, "QR-TEST") is ScanResult.Awarded)
        assertEquals(10, repo.score(first).first())
        assertEquals(10, repo.score(second).first())
    }

    @Test fun videoNoSeMarcaSinDescubrimiento() = runBlocking {
        val id = user()
        val place = point()
        repo.markVideoWatched(id, place)
        assertTrue(repo.history(id).first().isEmpty())
    }

    @Test fun videoSeMarcaUnaSolaVez() = runBlocking {
        val id = user()
        val place = point()
        repo.scanQr(id, "QR-TEST")
        repo.markVideoWatched(id, place)
        repo.markVideoWatched(id, place)
        assertNotNull(db.gameDao().discovery(id, place)?.watchedAt)
        assertEquals(2, repo.history(id).first().size)
    }

    @Test fun selfieSinQrPrevioEsRechazada() = runBlocking {
        val id = user()
        val place = point()
        assertFalse(repo.awardVerifiedSelfie(id, place, "content://foto"))
    }

    @Test fun selfieDeAdministradorEsRechazada() = runBlocking {
        val id = user("ADMIN")
        val place = point()
        assertFalse(repo.awardVerifiedSelfie(id, place, "content://foto"))
    }

    @Test fun selfieVerificadaSoloOtorgaUnaVez() = runBlocking {
        val id = user()
        val place = point()
        repo.scanQr(id, "QR-TEST")
        assertTrue(repo.awardVerifiedSelfie(id, place, "content://foto"))
        assertFalse(repo.awardVerifiedSelfie(id, place, "content://otra"))
        assertEquals(110, db.gameDao().totalPoints(id))
        assertEquals(1, db.gameDao().observeSelfies(id).first().size)
    }

    @Test fun accionesGuardanActualizanYEliminanLugares() = runBlocking {
        val initial = PointEntity(title = "Inicial", description = "D", latitude = 1.0,
            longitude = 2.0, qrPayload = "QRA")
        actions.savePoint(initial)
        val saved = db.gameDao().pointByQr("QRA")!!
        actions.savePoint(saved.copy(title = "Actualizado"))
        assertEquals("Actualizado", actions.point(saved.id)?.title)
        actions.deletePoint(saved)
        assertNull(actions.point(saved.id))
    }

    @Test fun accionesGuardanYActualizanVideos() = runBlocking {
        actions.saveVideo(VideoEntity(title = "Vídeo", topic = "IA", author = "Autor",
            videoUri = "https://example.org/video", introduction = "Intro"))
        val saved = db.gameDao().observeVideos().first().single()
        actions.saveVideo(saved.copy(title = "Nuevo título"))
        assertEquals("Nuevo título", actions.video(saved.id)?.title)
    }

    @Test fun accionesDeUsuariosRespetanRol() = runBlocking {
        val adminId = user("ADMIN", "admin")
        val clientId = user("CLIENT", "client")
        val admin = actions.user(adminId)!!
        val client = actions.user(clientId)!!
        assertFalse(actions.deleteUser(admin))
        actions.updateUser(client.copy(name = "Actualizado"))
        assertEquals("Actualizado", actions.user(clientId)?.name)
        assertTrue(actions.deleteUser(client))
        assertNull(actions.user(clientId))
    }

    @Test fun notificacionSePuedeMarcarLeida() = runBlocking {
        actions.addNotification("Aviso", "Mensaje")
        val id = user()
        val notification = db.gameDao().observeNotifications(id).first().single()
        assertFalse(notification.isRead)
        actions.readNotification(notification)
        assertTrue(db.gameDao().notificationById(notification.id)!!.isRead)
    }

    @Test fun cambioDeClaveInvalidaLaAnterior() = runBlocking {
        val id = user()
        val initial = actions.user(id)!!
        actions.changePassword(initial, "nuevaClave123")
        assertNull(repo.login("player", "clave1234"))
        assertNotNull(repo.login("player", "nuevaClave123"))
    }
}

package cl.triskeledu.aprendoia

import androidx.lifecycle.Observer
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.database.AppDatabase
import cl.triskeledu.aprendoia.data.entities.PointEntity
import cl.triskeledu.aprendoia.data.entities.UserEntity
import cl.triskeledu.aprendoia.data.repository.GameRepository
import cl.triskeledu.aprendoia.data.repository.ScanResult
import cl.triskeledu.aprendoia.domain.PasswordHasher
import cl.triskeledu.aprendoia.viewmodel.AuthViewModel
import cl.triskeledu.aprendoia.viewmodel.ContentViewModel
import cl.triskeledu.aprendoia.viewmodel.GameViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Pruebas de comportamiento real del MVVM sobre Room exclusivamente en memoria. */
@RunWith(AndroidJUnit4::class)
class ViewModelBehaviorCoverageInstrumentedTest {
    private val inst get() = InstrumentationRegistry.getInstrumentation()
    private lateinit var db: AppDatabase
    private lateinit var repository: GameRepository
    private lateinit var auth: AuthViewModel
    private lateinit var game: GameViewModel

    @Before fun before() {
        db = Room.inMemoryDatabaseBuilder(inst.targetContext, AppDatabase::class.java)
            .allowMainThreadQueries().build()
        repository = GameRepository(db)
        inst.runOnMainSync {
            auth = AuthViewModel(repository)
            game = GameViewModel(repository)
        }
    }

    @After fun after() { db.close() }

    private fun newUser(alias: String = "testuser", role: String = "CLIENT"): Long = runBlocking {
        val salt = PasswordHasher.newSalt()
        db.gameDao().insertUser(UserEntity(name = "Jugador de pruebas", alias = alias, role = role,
            passwordSalt = salt, passwordHash = PasswordHasher.hash("PruebaSegura123", salt)))
    }

    private fun newPoint(qr: String = "QR-MVVM-UNICO"): Long = runBlocking {
        db.gameDao().insertPoint(PointEntity(title = "Punto de prueba", description = "Lugar temporal",
            latitude = -33.44, longitude = -70.65, qrPayload = qr))
    }

    private fun login(alias: String, password: String): Boolean {
        val latch = CountDownLatch(1)
        var result: Boolean? = null
        inst.runOnMainSync {
            auth.login(alias, password) { value ->
                result = value
                latch.countDown()
            }
        }
        assertTrue("El callback de login no respondió", latch.await(8, TimeUnit.SECONDS))
        return result == true
    }

    private fun scan(id: Long, payload: String): ScanResult {
        val latch = CountDownLatch(1)
        var result: ScanResult? = null
        inst.runOnMainSync {
            game.scan(id, payload) { value ->
                result = value
                latch.countDown()
            }
        }
        assertTrue("El callback de QR no respondió", latch.await(8, TimeUnit.SECONDS))
        return requireNotNull(result)
    }

    @Test fun authLoginCorrectoActualizaUsuarioActivo() {
        val id = newUser()
        assertTrue(login("testuser", "PruebaSegura123"))
        inst.runOnMainSync { assertEquals(id, auth.activeUser.value?.id) }
    }

    @Test fun authLoginClaveIncorrectaNoActivaUsuario() {
        newUser()
        assertFalse(login("testuser", "incorrecta"))
        inst.runOnMainSync { assertNull(auth.activeUser.value) }
    }

    @Test fun authLoginAliasDesconocidoNoActivaUsuario() {
        assertFalse(login("usuario-que-no-existe", "PruebaSegura123"))
        inst.runOnMainSync { assertNull(auth.activeUser.value) }
    }

    @Test fun authLogoutLimpiaLaSesion() {
        newUser()
        assertTrue(login("testuser", "PruebaSegura123"))
        inst.runOnMainSync {
            auth.logout()
            assertNull(auth.activeUser.value)
        }
    }

    @Test fun authSegundoLoginFallidoBorraElUsuarioAnterior() {
        newUser()
        assertTrue(login("testuser", "PruebaSegura123"))
        assertFalse(login("testuser", "clave-invalida"))
        inst.runOnMainSync { assertNull(auth.activeUser.value) }
    }

    @Test fun gameScanQrValidoEntregaPuntos() {
        val id = newUser()
        newPoint()
        val result = scan(id, "QR-MVVM-UNICO")
        assertTrue(result is ScanResult.Awarded)
        assertEquals(10, (result as ScanResult.Awarded).points)
        assertEquals(10, runBlocking { db.gameDao().totalPoints(id) })
    }

    @Test fun gameScanQrRepetidoNoEntregaMasPuntos() {
        val id = newUser()
        newPoint()
        assertTrue(scan(id, "QR-MVVM-UNICO") is ScanResult.Awarded)
        assertTrue(scan(id, "QR-MVVM-UNICO") is ScanResult.AlreadyFound)
        assertEquals(10, runBlocking { db.gameDao().totalPoints(id) })
    }

    @Test fun gameScanQrInexistenteNoEntregaPuntos() {
        val id = newUser()
        assertEquals(ScanResult.InvalidQr, scan(id, "QR-DESCONOCIDO"))
        assertEquals(0, runBlocking { db.gameDao().totalPoints(id) })
    }

    @Test fun gameScanRechazaAdministrador() {
        val id = newUser(role = "ADMIN")
        newPoint()
        assertEquals(ScanResult.Unauthorized, scan(id, "QR-MVVM-UNICO"))
    }

    @Test fun gameScanRechazaUsuarioQueNoExiste() {
        newPoint()
        assertEquals(ScanResult.Unauthorized, scan(999999L, "QR-MVVM-UNICO"))
    }

    @Test fun gameViewModelPuntosReflejaLugaresDeRoom() {
        newPoint()
        val latch = CountDownLatch(1)
        var count = -1
        lateinit var observer: Observer<List<PointEntity>>
        observer = Observer { points ->
            if (points != null && points.isNotEmpty()) {
                count = points.size
                latch.countDown()
            }
        }
        inst.runOnMainSync { game.points.observeForever(observer) }
        try {
            assertTrue("No se observaron puntos", latch.await(8, TimeUnit.SECONDS))
            assertEquals(1, count)
        } finally {
            inst.runOnMainSync { game.points.removeObserver(observer) }
        }
    }

    @Test fun authViewModelUsuariosReflejaRegistroRoom() {
        newUser()
        val latch = CountDownLatch(1)
        var found = false
        val observer = Observer<List<UserEntity>> { users ->
            if (users?.any { it.alias == "testuser" } == true) {
                found = true
                latch.countDown()
            }
        }
        inst.runOnMainSync { auth.users.observeForever(observer) }
        try {
            assertTrue("No se observaron usuarios", latch.await(8, TimeUnit.SECONDS))
            assertTrue(found)
        } finally {
            inst.runOnMainSync { auth.users.removeObserver(observer) }
        }
    }

    @Test fun contentViewModelSeConstruyeConRepositorioReal() {
        inst.runOnMainSync {
            assertNotNull(ContentViewModel(repository))
        }
    }
}

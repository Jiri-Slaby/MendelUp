package cz.mendelup

import cz.mendelup.datastore.IDataStoreRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for DataStore Repository
 * Tests welcome shown and login state persistence
 */
class DataStoreRepositoryUnitTests {

    private lateinit var repository: FakeDataStoreRepository

    @Before
    fun setup() {
        repository = FakeDataStoreRepository()
    }

    // Priority: HIGH
    @Test
    fun welcomeShown_defaultValue_isFalse() = runTest {
        assertEquals(
            /* expected = */ false,
            /* actual = */ repository.isWelcomeShown()
        )
    }

    // Priority: HIGH
    @Test
    fun welcomeShown_setToTrue_returnsTrue() = runTest {
        repository.setWelcomeShown(true)
        assertEquals(
            /* expected = */ true,
            /* actual = */ repository.isWelcomeShown()
        )
    }

    // Priority: MEDIUM
    @Test
    fun welcomeShown_setToFalse_returnsFalse() = runTest {
        repository.setWelcomeShown(true)
        repository.setWelcomeShown(false)
        assertEquals(
            /* expected = */ false,
            /* actual = */ repository.isWelcomeShown()
        )
    }

    // Priority: HIGH
    @Test
    fun loginSuccessful_afterSet_returnsTrue() = runTest {
        repository.setLoginSuccessful()
        assertEquals(
            /* expected = */ true,
            /* actual = */ repository.getLoginSuccessful()
        )
    }
}

/**
 * Fake implementation of IDataStoreRepository for unit tests
 */
class FakeDataStoreRepository : IDataStoreRepository {
    private var welcomeShown = false
    private var loginSuccessful = false

    override suspend fun setLoginSuccessful() {
        loginSuccessful = true
    }

    override suspend fun getLoginSuccessful(): Boolean = loginSuccessful

    override suspend fun setWelcomeShown(shown: Boolean) {
        welcomeShown = shown
    }

    override suspend fun isWelcomeShown(): Boolean = welcomeShown
}

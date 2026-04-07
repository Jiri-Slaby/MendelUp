package cz.mendelup.fake

import cz.mendelup.datastore.IDataStoreRepository
import javax.inject.Inject

/**
 * Fake implementation of IDataStoreRepository for UI tests
 * Provides predictable behavior without actual DataStore
 */
class FakeDataStoreRepositoryImpl @Inject constructor() : IDataStoreRepository {
    
    private var welcomeShown = false
    private var loginSuccessful = true  // Default to true for testing
    
    override suspend fun setLoginSuccessful() {
        loginSuccessful = true
    }
    
    override suspend fun getLoginSuccessful(): Boolean = loginSuccessful
    
    override suspend fun setWelcomeShown(shown: Boolean) {
        welcomeShown = shown
    }
    
    override suspend fun isWelcomeShown(): Boolean = welcomeShown
    
    // Test helpers
    fun reset() {
        welcomeShown = false
        loginSuccessful = true
    }
    
    fun setWelcomeShownForTest(shown: Boolean) {
        welcomeShown = shown
    }
}

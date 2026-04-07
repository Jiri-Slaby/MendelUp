package cz.mendelup.datastore

interface IDataStoreRepository {
    suspend fun setLoginSuccessful()
    suspend fun getLoginSuccessful(): Boolean
    suspend fun setWelcomeShown(shown: Boolean)
    suspend fun isWelcomeShown(): Boolean
}

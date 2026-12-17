package app.threedollars.source

import kotlinx.coroutines.flow.Flow

interface LocalDataSource {

    suspend fun saveSocialAccessToken(token: String): Flow<Unit>
    suspend fun saveAccessToken(token: String): Flow<Unit>
    suspend fun saveVersionName(version: String): Flow<Unit>
    suspend fun saveApplicationId(applicationId: String): Flow<Unit>
    suspend fun saveDemoCode(code: String): Flow<Unit>

    fun getSocialAccessToken(): Flow<String>
    fun getAccessToken(): Flow<String>
    fun getVersionName(): Flow<String>
    fun getApplicationId(): Flow<String>
    fun getDemoCode(): Flow<String>

    fun isCouponNewBadgeShown(): Flow<Boolean>
    suspend fun saveCouponNewBadgeShown()
    fun isCouponTooltipShown(): Flow<Boolean>
    suspend fun saveCouponTooltipShown()

    fun isMessageMainTabTooltipShown(): Flow<Boolean>
    suspend fun saveMessageMainTabTooltipShown()
    fun isMessageSubTabTooltipShown(): Flow<Boolean>
    suspend fun saveMessageSubTabTooltipShown()
    suspend fun clearMessageTooltipShown()

    fun isInstagramPrecheckDismissed(): Flow<Boolean>
    suspend fun saveInstagramPrecheckDismissed()
    fun isInstagramConnectedOnDevice(): Flow<Boolean>
    suspend fun saveInstagramConnectedOnDevice()
}

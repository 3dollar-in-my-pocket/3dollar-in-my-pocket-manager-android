package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.dto.BossStoreRetrieveAroundDto
import app.threedollars.domain.dto.BossStoreRetrieveDto
import app.threedollars.domain.repository.StoreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BossStoreRetrieveUseCase @Inject constructor(private val storeRepository: StoreRepository) {

    fun getBossStoreRetrieveSpecific(bossStoreId: String, latitude: Double, longitude: Double): Flow<Resource<BossStoreRetrieveDto>> =
        storeRepository.getBossStoreRetrieveSpecific(bossStoreId, latitude, longitude)

    fun getBossStoreRetrieveMe(): Flow<Resource<BossStoreRetrieveDto>> = storeRepository.getBossStoreRetrieveMe()

    fun getBossStoreRetrieveAround(
        mapLatitude: Double,
        mapLongitude: Double,
        deviceLatitude: Double? = null,
        deviceLongitude: Double? = null,
    ): Flow<Resource<List<BossStoreRetrieveAroundDto>>> =
        storeRepository.getBossStoreRetrieveAround(mapLatitude, mapLongitude, deviceLatitude, deviceLongitude)
}

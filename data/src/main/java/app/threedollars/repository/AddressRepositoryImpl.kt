package app.threedollars.repository

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto
import app.threedollars.domain.repository.AddressRepository
import app.threedollars.source.RemoteDataSource
import javax.inject.Inject

internal class AddressRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
) : AddressRepository {

    override suspend fun getAddressByLocation(latitude: Double, longitude: Double): Resource<AddressDto> {
        val result = remoteDataSource.getAddressByLocation(latitude = latitude, longitude = longitude)
        val address = result.data
        return if (result is Resource.Success && address != null) {
            Resource.Success(data = address.toDto(), code = result.code)
        } else {
            Resource.Error(errorMessage = result.errorMessage, code = result.code)
        }
    }
}

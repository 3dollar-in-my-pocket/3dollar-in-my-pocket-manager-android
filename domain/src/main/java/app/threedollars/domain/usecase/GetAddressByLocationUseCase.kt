package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto
import app.threedollars.domain.repository.AddressRepository
import javax.inject.Inject

class GetAddressByLocationUseCase @Inject constructor(
    private val addressRepository: AddressRepository,
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): Resource<AddressDto> =
        addressRepository.getAddressByLocation(latitude = latitude, longitude = longitude)
}

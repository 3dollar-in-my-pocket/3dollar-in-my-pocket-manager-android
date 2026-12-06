package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.repository.StorePostRepository
import javax.inject.Inject

class PutStorePostStickersUseCase @Inject constructor(
    private val storePostRepository: StorePostRepository,
) {
    suspend operator fun invoke(storeId: String, postId: String, stickerIds: List<String>): Resource<String> =
        storePostRepository.putStorePostStickers(storeId = storeId, postId = postId, stickerIds = stickerIds)
}

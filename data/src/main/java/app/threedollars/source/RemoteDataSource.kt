package app.threedollars.source

import app.threedollars.common.Resource
import app.threedollars.data.model.Address
import app.threedollars.data.request.BossAccountInfoRequest
import app.threedollars.data.request.BossAccountSettingsRequest
import app.threedollars.data.request.BossDeviceRequest
import app.threedollars.data.request.BossLogoutRequest
import app.threedollars.data.request.BossStoreRequest
import app.threedollars.data.request.CouponRegisterRequest
import app.threedollars.data.request.LoginRequest
import app.threedollars.data.request.SignUpRequest
import app.threedollars.data.request.SnsLinkAuthorizationRequest
import app.threedollars.data.request.SnsLinkConnectRequest
import app.threedollars.data.request.StoreMessageCreateRequest
import app.threedollars.data.request.StorePostRequest
import app.threedollars.data.request.StorePreferenceRequest
import app.threedollars.data.response.AppStatusResponse
import app.threedollars.data.response.BossAccountInfoResponse
import app.threedollars.data.response.BossEnumsResponse
import app.threedollars.data.response.BossStoreRetrieveAroundResponse
import app.threedollars.data.response.BossStoreRetrieveResponse
import app.threedollars.data.response.CommentCreateResponse
import app.threedollars.data.response.CommentPresetResponse
import app.threedollars.data.response.CouponListResponse
import app.threedollars.data.response.CouponResponse
import app.threedollars.data.response.FaqCategoriesResponse
import app.threedollars.data.response.FaqResponse
import app.threedollars.data.response.ImageUploadResponse
import app.threedollars.data.response.LoginResponse
import app.threedollars.data.response.NonceResponse
import app.threedollars.data.response.SnsLinkAuthorizationResponse
import app.threedollars.data.response.SnsLinkListResponse
import app.threedollars.data.response.SnsLinkResponse
import app.threedollars.data.response.StickersReplaceRequest
import app.threedollars.data.response.StoreCategoriesResponse
import app.threedollars.data.response.StoreMessageCreateResponse
import app.threedollars.data.response.StoreMessageListResponse
import app.threedollars.data.response.StorePostCreateResponse
import app.threedollars.data.response.StorePostListResponse
import app.threedollars.data.response.StorePostResponse
import app.threedollars.data.response.StorePreferenceResponse
import app.threedollars.data.response.StoreRecommendationResponse
import app.threedollars.data.response.StoreReviewResponse
import app.threedollars.data.response.StoreReviewResponse.StoreReview
import kotlinx.coroutines.flow.Flow
import okhttp3.RequestBody

internal interface RemoteDataSource {
    suspend fun getAppStatus(): Resource<AppStatusResponse>

    fun login(loginRequest: LoginRequest): Flow<Resource<LoginResponse>>

    fun demoLogin(code: String): Flow<Resource<LoginResponse>>

    fun logout(bossLogoutRequest: BossLogoutRequest): Flow<Resource<String>>

    fun signUp(signUpRequest: SignUpRequest): Flow<Resource<LoginResponse>>

    fun signOut(): Flow<Resource<String>>

    fun getBossAccount(): Flow<Resource<BossAccountInfoResponse>>

    fun putBossAccount(bossAccountInfoRequest: BossAccountInfoRequest): Flow<Resource<String>>

    suspend fun patchAccountSettings(request: BossAccountSettingsRequest): Resource<String>

    fun putBossDevice(bossDeviceRequest: BossDeviceRequest): Flow<Resource<String>>

    fun putBossStore(
        bossStoreId: String,
        bossStoreRequest: BossStoreRequest,
    ): Flow<Resource<String>>

    fun patchBossStore(
        bossStoreId: String,
        bossStoreRequest: BossStoreRequest,
    ): Flow<Resource<String>>

    fun deleteBossStoreOpen(bossStoreId: String): Flow<Resource<String>>

    fun postBossStoreOpen(
        bossStoreId: String,
        mapLatitude: Double,
        mapLongitude: Double,
    ): Flow<Resource<String>>

    fun getBossStoreRetrieveSpecific(
        bossStoreId: String,
        latitude: Double,
        longitude: Double,
    ): Flow<Resource<BossStoreRetrieveResponse>>

    fun getBossStoreRetrieveMe(): Flow<Resource<BossStoreRetrieveResponse>>

    fun getBossStoreRetrieveAround(
        mapLatitude: Double,
        mapLongitude: Double,
        deviceLatitude: Double?,
        deviceLongitude: Double?,
    ): Flow<Resource<List<BossStoreRetrieveAroundResponse>>>

    fun getStoreRecommendation(storeId: String, date: String): Flow<Resource<StoreRecommendationResponse>>

    fun getBossEnums(): Flow<Resource<BossEnumsResponse>>

    fun getFaqCategories(): Flow<Resource<List<FaqCategoriesResponse>>>

    fun getFaqs(category: String = ""): Flow<Resource<List<FaqResponse>>>

    fun postImageUpload(
        fileType: String,
        requestBody: RequestBody,
    ): Flow<Resource<ImageUploadResponse>>

    fun postImageUploadBulk(
        fileType: String,
        requestBodyList: List<RequestBody>,
    ): Flow<Resource<List<ImageUploadResponse>>>

    fun getStoreCategories(): Flow<Resource<List<StoreCategoriesResponse>>>

    fun getStoreReviews(
        storeId: String,
        sort: String,
    ): Flow<Resource<StoreReviewResponse>>

    fun getStoreReviewDetail(
        storeId: String,
        reviewId: String,
    ): Flow<Resource<StoreReview>>

    fun postStoreReviewReport(
        storeId: String,
        reviewId: String,
        reasonDetail: String,
    ): Flow<Resource<String>>

    suspend fun postStoreReviewComment(
        storeId: String,
        reviewId: String,
        nonce: String,
        reviewComment: String,
    ): Resource<CommentCreateResponse>

    suspend fun putStickersReplace(
        storeId: String,
        reviewId: String,
        stickers: String,
    ): Resource<String>

    suspend fun deleteStoreReviewComment(
        storeId: String,
        reviewId: String,
        commentId: String,
    ): Resource<String>

    suspend fun postNonce(): Resource<NonceResponse>

    suspend fun postStoreCommentPreset(
        storeId: String,
        nonce: String,
        body: String,
    ): Resource<CommentPresetResponse.CommentPreset>

    suspend fun deleteStoreCommentPreset(
        storeId: String,
        presetId: String,
    ): Resource<String>

    suspend fun patchStoreCommentPreset(
        storeId: String,
        presetId: String,
        body: String,
    ): Resource<String>

    suspend fun getStoreCommentPresets(
        storeId: String,
    ): Resource<CommentPresetResponse>

    suspend fun getStorePosts(storeId: String, size: Int, cursor: String?): Resource<StorePostListResponse>

    suspend fun postStorePost(storeId: String, request: StorePostRequest): Resource<StorePostCreateResponse>

    suspend fun patchStorePost(storeId: String, postId: String, request: StorePostRequest): Resource<StorePostResponse>

    suspend fun deleteStorePost(storeId: String, postId: String): Resource<String>

    suspend fun getAddressByLocation(latitude: Double, longitude: Double): Resource<Address>

    suspend fun putStorePostStickers(storeId: String, postId: String, request: StickersReplaceRequest): Resource<String>

    suspend fun getStorePreference(storeId: String): Resource<StorePreferenceResponse>

    suspend fun patchStorePreference(storeId: String, request: StorePreferenceRequest): Resource<String>

    suspend fun getCoupons(storeId: String, statuses: List<String>, size: Int, cursor: String?): Resource<CouponListResponse>

    suspend fun postCoupon(storeId: String, nonce: String, request: CouponRegisterRequest): Resource<CouponResponse>

    suspend fun putCouponClose(storeId: String, couponId: String): Resource<String>

    suspend fun getStoreMessages(storeId: String, size: Int, cursor: String?): Resource<StoreMessageListResponse>

    suspend fun postStoreMessage(storeId: String, nonce: String, request: StoreMessageCreateRequest): Resource<StoreMessageCreateResponse>

    suspend fun getSnsLinks(storeId: String): Resource<SnsLinkListResponse>

    suspend fun postSnsLinkAuthorization(storeId: String, snsPlatform: String, request: SnsLinkAuthorizationRequest): Resource<SnsLinkAuthorizationResponse>

    suspend fun postSnsLinkConnect(storeId: String, snsPlatform: String, request: SnsLinkConnectRequest): Resource<SnsLinkResponse>

    suspend fun deleteSnsLink(storeId: String, snsLinkId: String): Resource<String>
}

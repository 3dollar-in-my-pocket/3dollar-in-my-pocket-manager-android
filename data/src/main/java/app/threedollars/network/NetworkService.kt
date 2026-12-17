package app.threedollars.network

import app.threedollars.data.BaseResponse
import app.threedollars.data.model.Address
import app.threedollars.data.request.BossAccountInfoRequest
import app.threedollars.data.request.BossAccountSettingsRequest
import app.threedollars.data.request.BossDeviceRequest
import app.threedollars.data.request.BossLogoutRequest
import app.threedollars.data.request.BossStoreRequest
import app.threedollars.data.request.CommentPresetRequest
import app.threedollars.data.request.CouponRegisterRequest
import app.threedollars.data.request.LoginRequest
import app.threedollars.data.request.NonceRequest
import app.threedollars.data.request.ReportRequest
import app.threedollars.data.request.ReviewCommentRequest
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
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

internal interface NetworkService {

    @GET("v1/app/status")
    suspend fun getAppStatus(): Response<BaseResponse<AppStatusResponse>>

    @POST("v1/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<BaseResponse<LoginResponse>>

    @POST("login/demo")
    suspend fun demoLogin(@Query("code") code: String): Response<BaseResponse<LoginResponse>>

    @POST("v1/auth/logout")
    suspend fun logout(@Body bossLogoutRequest: BossLogoutRequest): Response<BaseResponse<String>>

    @POST("v1/auth/signup")
    suspend fun signUp(@Body signUpRequest: SignUpRequest): Response<BaseResponse<LoginResponse>>

    @DELETE("v1/auth/signout")
    suspend fun signOut(): Response<BaseResponse<String>>

    @GET("v1/boss/account/me")
    suspend fun getBossAccount(): Response<BaseResponse<BossAccountInfoResponse>>

    @PUT("v1/boss/account/me")
    suspend fun putBossAccount(@Body bossAccountInfoRequest: BossAccountInfoRequest): Response<BaseResponse<String>>

    @PATCH("v1/my/account-settings")
    suspend fun patchAccountSettings(@Body bossAccountSettingsRequest: BossAccountSettingsRequest): Response<BaseResponse<String>>

    @PUT("v2/device")
    suspend fun putBossDevice(@Body bossDeviceRequest: BossDeviceRequest): Response<BaseResponse<String>>

    @PUT("v1/boss/store/{bossStoreId}")
    suspend fun putBossStore(
        @Path("bossStoreId") bossStoreId: String,
        @Body bossStoreRequest: BossStoreRequest,
    ): Response<BaseResponse<String>>

    @PATCH("v1/boss/store/{bossStoreId}")
    suspend fun patchBossStore(
        @Path("bossStoreId") bossStoreId: String,
        @Body bossStoreRequest: BossStoreRequest,
    ): Response<BaseResponse<String>>

    @DELETE("v1/boss/store/{bossStoreId}/close")
    suspend fun deleteBossStoreOpen(@Path("bossStoreId") bossStoreId: String): Response<BaseResponse<String>>

    @POST("v1/boss/store/{bossStoreId}/open")
    suspend fun postBossStoreOpen(
        @Path("bossStoreId") bossStoreId: String,
        @Query("mapLatitude") mapLatitude: Double,
        @Query("mapLongitude") mapLongitude: Double,
    ): Response<BaseResponse<String>>

    @GET("v1/boss/store/{bossStoreId}")
    suspend fun getBossStoreRetrieveSpecific(
        @Path("bossStoreId") bossStoreId: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
    ): Response<BaseResponse<BossStoreRetrieveResponse>>

    @GET("v1/boss/store/me")
    suspend fun getBossStoreRetrieveMe(): Response<BaseResponse<BossStoreRetrieveResponse>>

    @GET("v1/boss/stores/around")
    suspend fun getBossStoreRetrieveAround(
        @Query("categoryId") categoryId: String = "",
        @Query("distanceKm") distanceKm: Int = 1,
        @Query("mapLatitude") mapLatitude: Double,
        @Query("mapLongitude") mapLongitude: Double,
        @Query("orderType") orderType: String = "DISTANCE_ASC",
        @Query("size") size: Int = 30,
        @Header("X-Device-Latitude") deviceLatitude: Double? = null,
        @Header("X-Device-Longitude") deviceLongitude: Double? = null,
    ): Response<BaseResponse<List<BossStoreRetrieveAroundResponse>>>

    @GET("v1/store/{storeId}/recommendation")
    suspend fun getStoreRecommendation(
        @Path("storeId") storeId: String,
        @Query("date") date: String
    ): Response<BaseResponse<StoreRecommendationResponse>>

    @GET("v1/enums")
    suspend fun getBossEnums(): Response<BaseResponse<BossEnumsResponse>>

    @GET("v1/faq/categories")
    suspend fun getFaqCategories(): Response<BaseResponse<List<FaqCategoriesResponse>>>

    @GET("v1/faqs")
    suspend fun getFaqs(@Query("category") category: String = ""): Response<BaseResponse<List<FaqResponse>>>

    @Multipart
    @POST("v1/upload/{fileType}")
    suspend fun postImageUpload(
        @Path("fileType") fileType: String,
        @Part file: MultipartBody.Part,
    ): Response<BaseResponse<ImageUploadResponse>>

    @Multipart
    @POST("v1/upload/{fileType}/bulk")
    suspend fun postImageUploadBulk(
        @Path("fileType") fileType: String,
        @Part files: List<MultipartBody.Part>,
    ): Response<BaseResponse<List<ImageUploadResponse>>>

    @GET("v2/store-categories")
    suspend fun getStoreCategories(): Response<BaseResponse<List<StoreCategoriesResponse>>>

    @GET("v1/store/{storeId}/reviews")
    suspend fun getStoreReviews(
        @Path("storeId") storeId: String,
        @Query("sort") sort: String,
        @Query("size") size: Int? = null,
        @Query("cursor") cursor: String? = null,
    ): Response<BaseResponse<StoreReviewResponse>>

    @GET("v1/store/{storeId}/review/{reviewId}")
    suspend fun getStoreReviewDetail(
        @Path("storeId") storeId: String,
        @Path("reviewId") reviewId: String,
    ): Response<BaseResponse<StoreReview>>

    @POST("v1/store/{storeId}/review/{reviewId}/report")
    suspend fun postStoreReviewReport(
        @Path("storeId") storeId: String,
        @Path("reviewId") reviewId: String,
        @Body reportRequest: ReportRequest,
    ): Response<BaseResponse<String>>

    @POST("v1/nonce")
    suspend fun postNonce(
        @Body nonceRequest: NonceRequest = NonceRequest(),
    ): Response<BaseResponse<NonceResponse>>

    @POST("v1/store/{storeId}/review/{reviewId}/comment")
    suspend fun postStoreReviewComment(
        @Path("storeId") storeId: String,
        @Path("reviewId") reviewId: String,
        @Header("X-Nonce-Token") nonce: String,
        @Body reviewCommentRequest: ReviewCommentRequest,
    ): Response<BaseResponse<CommentCreateResponse>>

    @PUT("v1/store/{storeId}/review/{reviewId}/stickers")
    suspend fun putStickersReplace(
        @Path("storeId") storeId: String,
        @Path("reviewId") reviewId: String,
        @Body stickersReplaceRequest: StickersReplaceRequest,
    ): Response<BaseResponse<String>>

    @DELETE("v1/store/{storeId}/review/{reviewId}/comment/{commentId}")
    suspend fun deleteStoreReviewComment(
        @Path("storeId") storeId: String,
        @Path("reviewId") reviewId: String,
        @Path("commentId") commentId: String,
    ): Response<BaseResponse<String>>

    @POST("v1/store/{storeId}/comment-preset")
    suspend fun postStoreCommentPreset(
        @Path("storeId") storeId: String,
        @Header("X-Nonce-Token") nonce: String,
        @Body commentPresetRequest: CommentPresetRequest,
    ): Response<BaseResponse<CommentPresetResponse.CommentPreset>>

    @DELETE("v1/store/{storeId}/comment-preset/{presetId}")
    suspend fun deleteStoreCommentPreset(
        @Path("storeId") storeId: String,
        @Path("presetId") presetId: String,
    ): Response<BaseResponse<String>>

    @PATCH("v1/store/{storeId}/comment-preset/{presetId}")
    suspend fun patchStoreCommentPreset(
        @Path("storeId") storeId: String,
        @Path("presetId") presetId: String,
        @Body commentPresetRequest: CommentPresetRequest,
    ): Response<BaseResponse<String>>

    @GET("v1/store/{storeId}/comment-presets")
    suspend fun getStoreCommentPresets(
        @Path("storeId") storeId: String,
    ): Response<BaseResponse<CommentPresetResponse>>

    @GET("v1/store/{storeId}/news-posts")
    suspend fun getStorePosts(
        @Path("storeId") storeId: String,
        @Query("size") size: Int,
        @Query("cursor") cursor: String? = null,
    ): Response<BaseResponse<StorePostListResponse>>

    @POST("v1/store/{storeId}/news-post")
    suspend fun postStorePost(
        @Path("storeId") storeId: String,
        @Body storePostRequest: StorePostRequest,
    ): Response<BaseResponse<StorePostCreateResponse>>

    @PATCH("v1/store/{storeId}/news-post/{postId}")
    suspend fun patchStorePost(
        @Path("storeId") storeId: String,
        @Path("postId") postId: String,
        @Body storePostRequest: StorePostRequest,
    ): Response<BaseResponse<StorePostResponse>>

    @PUT("v1/store/{storeId}/news-post/{postId}/stickers")
    suspend fun putStorePostStickers(
        @Path("storeId") storeId: String,
        @Path("postId") postId: String,
        @Body stickersReplaceRequest: StickersReplaceRequest,
    ): Response<BaseResponse<String>>

    @DELETE("v1/store/{storeId}/news-post/{postId}")
    suspend fun deleteStorePost(
        @Path("storeId") storeId: String,
        @Path("postId") postId: String,
    ): Response<BaseResponse<String>>

    @GET("v1/addresses/by-location")
    suspend fun getAddressByLocation(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
    ): Response<BaseResponse<Address>>

    @GET("v1/store/{storeId}/preference")
    suspend fun getStorePreference(
        @Path("storeId") storeId: String,
    ): Response<BaseResponse<StorePreferenceResponse>>

    @PATCH("v1/store/{storeId}/preference")
    suspend fun patchStorePreference(
        @Path("storeId") storeId: String,
        @Body storePreferenceRequest: StorePreferenceRequest,
    ): Response<BaseResponse<String>>

    @GET("v1/store/{storeId}/coupons")
    suspend fun getCoupons(
        @Path("storeId") storeId: String,
        @Query("statuses") statuses: List<String>,
        @Query("size") size: Int,
        @Query("cursor") cursor: String? = null,
    ): Response<BaseResponse<CouponListResponse>>

    @POST("v1/store/{storeId}/coupon")
    suspend fun postCoupon(
        @Path("storeId") storeId: String,
        @Header("X-Nonce-Token") nonce: String,
        @Body couponRegisterRequest: CouponRegisterRequest,
    ): Response<BaseResponse<CouponResponse>>

    @PUT("v1/store/{storeId}/coupon/{couponId}/close")
    suspend fun putCouponClose(
        @Path("storeId") storeId: String,
        @Path("couponId") couponId: String,
    ): Response<BaseResponse<String>>

    @GET("v1/store/{storeId}/messages")
    suspend fun getStoreMessages(
        @Path("storeId") storeId: String,
        @Query("size") size: Int,
        @Query("cursor") cursor: String? = null,
    ): Response<BaseResponse<StoreMessageListResponse>>

    @POST("v1/store/{storeId}/message")
    suspend fun postStoreMessage(
        @Path("storeId") storeId: String,
        @Header("X-Nonce-Token") nonce: String,
        @Body storeMessageCreateRequest: StoreMessageCreateRequest,
    ): Response<BaseResponse<StoreMessageCreateResponse>>

    @GET("v1/boss/store/{storeId}/sns-links")
    suspend fun getSnsLinks(
        @Path("storeId") storeId: String,
    ): Response<BaseResponse<SnsLinkListResponse>>

    @POST("v1/boss/store/{storeId}/sns-link/{snsPlatform}/authorization")
    suspend fun postSnsLinkAuthorization(
        @Path("storeId") storeId: String,
        @Path("snsPlatform") snsPlatform: String,
        @Body snsLinkAuthorizationRequest: SnsLinkAuthorizationRequest,
    ): Response<BaseResponse<SnsLinkAuthorizationResponse>>

    @POST("v1/boss/store/{storeId}/sns-link/{snsPlatform}")
    suspend fun postSnsLinkConnect(
        @Path("storeId") storeId: String,
        @Path("snsPlatform") snsPlatform: String,
        @Body snsLinkConnectRequest: SnsLinkConnectRequest,
    ): Response<BaseResponse<SnsLinkResponse>>

    @DELETE("v1/boss/store/{storeId}/sns-link/{snsLinkId}")
    suspend fun deleteSnsLink(
        @Path("storeId") storeId: String,
        @Path("snsLinkId") snsLinkId: String,
    ): Response<BaseResponse<String>>
}

package app.threedollars.manager.feature.storemanagement

import app.threedollars.common.StoreManagementTab

internal fun StoreManagementTab.toScreenType(): ScreenType =
    when (this) {
        StoreManagementTab.INFO -> ScreenType.STORE_INFO
        StoreManagementTab.REVIEWS -> ScreenType.REVIEW_INFO
        StoreManagementTab.NEWS -> ScreenType.STORE_POST
        StoreManagementTab.MESSAGES -> ScreenType.MESSAGE
        StoreManagementTab.COUPONS -> ScreenType.COUPON
        StoreManagementTab.PROFILE_EDIT -> ScreenType.PROFILE_EDIT
    }

internal val StoreManagementTab.requiresLoadedStore: Boolean
    get() = this == StoreManagementTab.PROFILE_EDIT

internal fun StoreManagementViewModel.openTab(tab: StoreManagementTab) {
    when (val screenType = tab.toScreenType()) {
        ScreenType.MESSAGE -> onMessageTabClicked()
        ScreenType.COUPON -> onCouponTabClicked()
        else -> updateScreenType(screenType)
    }
}

package app.threedollars.manager.feature.storemanagement.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import app.threedollars.common.analytics.AnalyticsLogger
import app.threedollars.common.ext.toast
import app.threedollars.manager.feature.storemanagement.BuildConfig
import app.threedollars.manager.feature.storemanagement.R
import app.threedollars.manager.feature.storemanagement.StoreManagementLog

internal data class CustomerStoreLink(
    val userAppPackage: String,
    val appUri: String,
    val webUrl: String,
) {
    companion object {
        fun of(storeId: String, isDevBuild: Boolean): CustomerStoreLink {
            val query = "storeId=$storeId&view=expanded"
            return CustomerStoreLink(
                userAppPackage = if (isDevBuild) USER_APP_PACKAGE_DEV else USER_APP_PACKAGE,
                appUri = "$USER_APP_SCHEME://store?$query",
                webUrl = "${if (isDevBuild) WEB_HOST_DEV else WEB_HOST}/store?$query",
            )
        }

        private const val USER_APP_SCHEME = "dollars"
        private const val USER_APP_PACKAGE = "com.zion830.threedollars"
        private const val USER_APP_PACKAGE_DEV = "com.zion830.threedollars.dev"
        private const val WEB_HOST = "https://app.threedollars.co.kr"
        private const val WEB_HOST_DEV = "https://app.dev.threedollars.co.kr"
    }
}

internal fun openCustomerStoreView(context: Context, storeId: String) {
    AnalyticsLogger.logEvent(
        context,
        StoreManagementLog.EVENT_CLICK_CUSTOMER_STORE_VIEW,
        mapOf(StoreManagementLog.PARAM_SCREEN to StoreManagementLog.SCREEN_MY_STORE_INFO),
    )
    val link = CustomerStoreLink.of(storeId = storeId, isDevBuild = BuildConfig.DEBUG)
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link.appUri)).setPackage(link.userAppPackage)
    try {
        context.startActivity(appIntent)
    } catch (_: ActivityNotFoundException) {
        openWebFallback(context, link.webUrl)
    }
}

private fun openWebFallback(context: Context, webUrl: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)))
    } catch (_: ActivityNotFoundException) {
        context.toast(R.string.my_store_customer_view_unavailable)
    }
}

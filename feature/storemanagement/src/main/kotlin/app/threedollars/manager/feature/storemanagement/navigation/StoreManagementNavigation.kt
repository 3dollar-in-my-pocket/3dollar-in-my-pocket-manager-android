package app.threedollars.manager.feature.storemanagement.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import app.threedollars.common.StoreManagementTab
import app.threedollars.common.TabRoute
import app.threedollars.manager.feature.storemanagement.StoreManagementRoute
import app.threedollars.manager.feature.storemanagement.components.coupon.CouponViewModel
import app.threedollars.manager.feature.storemanagement.components.coupon.RegisterCouponRoute as RegisterCouponScreenRoute
import app.threedollars.manager.feature.storemanagement.components.storepost.StorePostViewModel
import app.threedollars.manager.feature.storemanagement.components.storepost.UploadPostRoute
import kotlinx.serialization.Serializable

@Serializable
internal data object UploadStorePostRoute

@Serializable
internal data object RegisterCouponRoute

fun NavController.navigateStoreManagement(
    navOptions: NavOptions,
) {
    navigate(
        route = TabRoute.StoreManagement,
        navOptions = navOptions
    )
}

fun NavGraphBuilder.storeManagementNavGraph(
    navController: NavController,
    onAllReviewNavigate: (String?) -> Unit,
    requestedTab: () -> StoreManagementTab?,
    onRequestedTabHandled: () -> Unit,
) {
    composable<TabRoute.StoreManagement> {
        StoreManagementRoute(
            onAllReviewNavigate = onAllReviewNavigate,
            onUploadPostNavigate = { navController.navigate(UploadStorePostRoute) },
            onRegisterCouponNavigate = { navController.navigate(RegisterCouponRoute) },
            requestedTab = requestedTab(),
            onRequestedTabHandled = onRequestedTabHandled,
        )
    }
    composable<UploadStorePostRoute> { entry ->
        val storeManagementEntry = remember(entry) { navController.getBackStackEntry<TabRoute.StoreManagement>() }
        val viewModel: StorePostViewModel = hiltViewModel(storeManagementEntry)
        UploadPostRoute(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
        )
    }
    composable<RegisterCouponRoute> { entry ->
        val storeManagementEntry = remember(entry) { navController.getBackStackEntry<TabRoute.StoreManagement>() }
        val viewModel: CouponViewModel = hiltViewModel(storeManagementEntry)
        RegisterCouponScreenRoute(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
        )
    }
}

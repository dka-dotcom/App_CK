package com.example.shopapp.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.shopapp.screen.*
import com.example.shopapp.viewmodel.*

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    // KHỞI TẠO CÁC VIEWMODEL Ở ĐÂY ĐỂ DÙNG CHUNG CHO TOÀN APP
    // Giúp dữ liệu không bị mất khi chuyển màn hình
    val authViewModel: AuthViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()

    // Lấy Role
    val authState by authViewModel.authState.collectAsState()
    val userRole = (authState as? AuthState.LoggedIn)?.user?.role ?: "user"

    // Kiểm tra route hiện tại để ẩn/hiện BottomBar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != Routes.LOGIN

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                DynamicBottomBar(navController, currentRoute, userRole)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            // --- CÁC MÀN HÌNH CHUNG ---
            composable(Routes.LOGIN) { LoginScreen(authViewModel) }
            composable(Routes.PROFILE) { ProfileScreen(navController, authViewModel) }

            // --- CÁC MÀN HÌNH KHÁCH HÀNG ---
            composable(Routes.HOME) {
                // Truyền productViewModel đã tạo ở trên vào đây
                HomeScreen(navController, cartViewModel, productViewModel)
            }
            composable(Routes.CART) { CartScreen(navController, cartViewModel) }

            composable(Routes.PRODUCT_DETAIL + "/{productId}") { backStack ->
                val productId = backStack.arguments?.getString("productId") ?: ""
                // Truyền productViewModel vào để lấy được thông tin sản phẩm
                ProductDetailScreen(navController, productId, cartViewModel, productViewModel)
            }

            // MÀN HÌNH XEM TẤT CẢ
            composable("${Routes.ALL_PRODUCTS}/{type}") { backStack ->
                val type = backStack.arguments?.getString("type") ?: "all"
                // QUAN TRỌNG: Phải truyền productViewModel vào đây thì mới có dữ liệu
                AllProductsScreen(navController, type, productViewModel)
            }

            // --- CÁC MÀN HÌNH ADMIN ---
            composable(Routes.ADMIN_DASHBOARD) { AdminDashboardScreen() }

            composable(Routes.ADMIN_PRODUCTS) {
                // Admin cũng cần dùng chung ViewModel này để thấy cập nhật mới nhất
                AdminProductListScreen(navController, productViewModel)
            }

            composable(Routes.ADMIN_ORDERS) {
                val orderVM: OrderViewModel = viewModel()
                LaunchedEffect(Unit) { orderVM.loadAllOrdersForAdmin() }
                AdminOrderList(orderVM, navController)
            }

            composable(Routes.ORDER_DETAIL + "/{orderId}") { backStack ->
                val orderId = backStack.arguments?.getString("orderId") ?: ""
                OrderDetailScreen(navController, orderId, authViewModel = authViewModel)
            }

            composable(
                route = "${Routes.ADD_EDIT_PRODUCT}?productId={productId}",
                arguments = listOf(androidx.navigation.navArgument("productId") { nullable = true })
            ) { backStack ->
                val productId = backStack.arguments?.getString("productId")
                // Truyền viewModel vào form sửa để lấy dữ liệu cũ
                AddEditProductScreen(navController, productId, productViewModel)
            }
        }
    }

    // Logic điều hướng sau khi Login
    LaunchedEffect(authState) {
        if (authState is AuthState.LoggedIn) {
            val role = (authState as AuthState.LoggedIn).user.role
            if (navController.currentDestination?.route == Routes.LOGIN) {
                navController.navigate(if (role == "admin") Routes.ADMIN_DASHBOARD else Routes.HOME) {
                    popUpTo(0)
                }
            }
        } else if (authState is AuthState.LoggedOut) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) }
        }
    }
}

@Composable
fun DynamicBottomBar(navController: NavController, currentRoute: String?, userRole: String) {
    val userItems = listOf(
        Triple(Routes.HOME, "Trang chủ", Icons.Default.Home),
        Triple(Routes.CART, "Giỏ hàng", Icons.Default.ShoppingCart),
        Triple(Routes.PROFILE, "Tài khoản", Icons.Default.Person)
    )

    val adminItems = listOf(
        Triple(Routes.ADMIN_DASHBOARD, "Trang chủ", Icons.Default.Home),
        Triple(Routes.ADMIN_PRODUCTS, "Sản phẩm", Icons.Default.Star),
        Triple(Routes.ADMIN_ORDERS, "Đơn hàng", Icons.Default.List),
        Triple(Routes.PROFILE, "Tài khoản", Icons.Default.Person)
    )

    val items = if (userRole == "admin") adminItems else userItems

    NavigationBar {
        items.forEach { (route, title, icon) ->
            val isSelected = currentRoute == route ||
                    (route == Routes.HOME && currentRoute?.startsWith(Routes.PRODUCT_DETAIL) == true) ||
                    (route == Routes.HOME && currentRoute?.startsWith(Routes.ALL_PRODUCTS) == true)

            NavigationBarItem(
                icon = { Icon(icon, contentDescription = title) },
                label = { Text(title) },
                selected = isSelected,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
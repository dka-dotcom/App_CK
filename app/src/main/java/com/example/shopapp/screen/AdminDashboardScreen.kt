package com.example.shopapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopapp.viewmodel.OrderViewModel
import com.example.shopapp.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminDashboardScreen() {
    val orderViewModel: OrderViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()

    // Load dữ liệu mới nhất
    LaunchedEffect(Unit) {
        orderViewModel.loadAllOrdersForAdmin()
    }

    // TÍNH TOÁN SỐ LIỆU
    val totalOrders = orderViewModel.orders.size
    val totalRevenue = orderViewModel.orders.sumOf { it.totalPrice }
    val totalProducts = productViewModel.products.size
    // Tính tổng sản phẩm đã bán (cộng dồn số lượng trong từng đơn)
    val soldProducts = orderViewModel.orders.sumOf { order ->
        order.items.sumOf { it.quantity }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Tổng quan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // Card Tổng Doanh Thu (Màu xanh lá)
        StatCard(
            title = "Tổng doanh thu",
            value = formatDashMoney(totalRevenue),
            icon = Icons.Default.Star,
            color = Color(0xFF4CAF50)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            // Card Tổng Đơn (Màu Cam)
            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    title = "Đơn hàng",
                    value = "$totalOrders",
                    icon = Icons.Default.List,
                    color = Color(0xFFFF9800)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Card Tổng SP Đã bán (Màu Xanh Dương)
            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    title = "Đã bán",
                    value = "$soldProducts SP",
                    icon = Icons.Default.ShoppingCart,
                    color = Color(0xFF2196F3)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card Tổng SP trong kho (Màu Tím)
        StatCard(
            title = "Sản phẩm trong kho",
            value = "$totalProducts loại",
            icon = Icons.Default.DateRange,
            color = Color(0xFF9C27B0)
        )
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

private fun formatDashMoney(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}
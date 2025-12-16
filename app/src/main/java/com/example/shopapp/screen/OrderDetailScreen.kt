package com.example.shopapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.shopapp.viewmodel.AuthState
import com.example.shopapp.viewmodel.AuthViewModel
import com.example.shopapp.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    navController: NavController,
    orderId: String,
    orderViewModel: OrderViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    // Load đơn hàng
    LaunchedEffect(orderId) {
        orderViewModel.getOrderById(orderId)
    }

    val order = orderViewModel.selectedOrder

    // Lấy quyền người dùng (User hay Admin)
    val authState by authViewModel.authState.collectAsState()
    val userRole = (authState as? AuthState.LoggedIn)?.user?.role ?: "user"
    val isAdmin = userRole == "admin"

    // State cho Dropdown menu (Chỉ dùng nếu là Admin)
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết đơn hàng") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (order == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // Định nghĩa màu và tên trạng thái
            val (statusText, statusColor) = when (order.status) {
                "pending" -> "Chờ xử lý" to Color(0xFFFFA000)
                "confirmed" -> "Đã duyệt" to Color(0xFF2196F3)
                "shipped" -> "Đang giao" to Color(0xFF9C27B0)
                "delivered" -> "Đã giao" to Color(0xFF4CAF50)
                "cancelled" -> "Đã hủy" to Color(0xFFF44336)
                else -> "Khác" to Color.Gray
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // 1. Thông tin chung
                Text("Mã đơn: #${order.id.takeLast(8).uppercase()}", style = MaterialTheme.typography.titleMedium)
                Text("Ngày đặt: ${formatDateDetail(order.createdAt)}", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // 2. KHU VỰC TRẠNG THÁI (UPDATE LOGIC)
                Text("Trạng thái đơn hàng:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Hiển thị trạng thái hiện tại (Chip màu)
                    Surface(
                        color = statusColor.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = statusText,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (isAdmin) {
                        Box {
                            Button(onClick = { expanded = true }) {
                                Text("Cập nhật")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                val options = listOf(
                                    "pending" to "Chờ xử lý",
                                    "confirmed" to "Duyệt đơn",
                                    "shipped" to "Đang giao",
                                    "delivered" to "Đã giao hàng"
                                )

                                options.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            orderViewModel.updateOrderStatus(order.id, key)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // 3. Thông tin giao hàng
                Text("Thông tin giao hàng", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Người nhận: ${order.fullName}")
                Text("SĐT: ${order.phoneNumber}")
                Text("Địa chỉ: ${order.address}")

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // 4. Danh sách sản phẩm
                Text("Sản phẩm (${order.items.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(order.items) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.imageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(60.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Medium)
                                Text("${item.quantity} x ${formatMoney(item.price)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(formatMoney(item.price * item.quantity), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // 5. Tổng tiền
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tổng cộng:", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = formatMoney(order.totalPrice),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Các hàm Utils (nếu chưa tách file thì để đây)
fun formatMoney(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}

fun formatDateDetail(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
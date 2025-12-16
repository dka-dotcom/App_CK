package com.example.shopapp.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.shopapp.model.Order
import com.example.shopapp.model.Product
import com.example.shopapp.nav.Routes
import com.example.shopapp.viewmodel.OrderViewModel
import com.example.shopapp.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// --- MÀU SẮC CHỦ ĐẠO ---
val AdminPrimaryColor = Color(0xFF3F51B5) // Màu xanh dương đậm
val AdminBgColor = Color(0xFFF5F5F5)      // Màu nền xám nhạt

// -----------------------------------------------------------
// PHẦN 1: QUẢN LÝ ĐƠN HÀNG
// -----------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderList(orderViewModel: OrderViewModel, navController: NavController) {
    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Quản lý đơn hàng",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (orderViewModel.orders.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Chưa có đơn hàng nào", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(orderViewModel.orders) { order ->
                    AdminOrderRow(
                        order = order,
                        onUpdateStatus = { newStatus -> orderViewModel.updateOrderStatus(order.id, newStatus) },
                        onClick = { navController.navigate("${Routes.ORDER_DETAIL}/${order.id}") }
                    )
                }
            }
        }
    }
}

@Composable
fun AdminOrderRow(
    order: Order,
    onUpdateStatus: (String) -> Unit,
    onClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Logic hiển thị màu sắc trạng thái (Pastel)
    val (statusText, statusBg, statusColor) = when (order.status) {
        "pending" -> Triple("Chờ xử lý", Color(0xFFFFF3E0), Color(0xFFEF6C00))
        "confirmed" -> Triple("Đã duyệt", Color(0xFFE3F2FD), Color(0xFF1976D2))
        "shipped" -> Triple("Đang giao", Color(0xFFF3E5F5), Color(0xFF7B1FA2))
        "delivered" -> Triple("Đã giao", Color(0xFFE8F5E9), Color(0xFF388E3C))
        "cancelled" -> Triple("Đã hủy", Color(0xFFFFEBEE), Color(0xFFD32F2F))
        else -> Triple("Khác", Color.LightGray, Color.Black)
    }

    Card(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AdminBgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${order.id.takeLast(8).uppercase()}", fontWeight = FontWeight.Bold)
                Text(formatDateAdmin(order.createdAt), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Khách: ${order.fullName}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Tổng tiền: ${formatMoneyAdmin(order.totalPrice)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AdminPrimaryColor
            )

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.5f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Box {
                    Button(
                        onClick = { expanded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimaryColor),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Cập nhật", fontSize = 12.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(text = { Text("Chờ xử lý") }, onClick = { onUpdateStatus("pending"); expanded = false })
                        DropdownMenuItem(text = { Text("Duyệt đơn") }, onClick = { onUpdateStatus("confirmed"); expanded = false })
                        DropdownMenuItem(text = { Text("Đang giao") }, onClick = { onUpdateStatus("shipped"); expanded = false })
                        DropdownMenuItem(text = { Text("Đã giao hàng") }, onClick = { onUpdateStatus("delivered"); expanded = false })
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------
// PHẦN 2: QUẢN LÝ SẢN PHẨM (CÓ TÌM KIẾM)
// -----------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductListScreen(
    navController: NavController,
    productViewModel: ProductViewModel = viewModel()
) {
    // STATE TÌM KIẾM
    var searchText by remember { mutableStateOf("") }

    // LOGIC LỌC SẢN PHẨM THEO TÊN
    val filteredProducts = productViewModel.products.filter { product ->
        product.name.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Kho sản phẩm",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.ADD_EDIT_PRODUCT) },
                containerColor = AdminPrimaryColor,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // THANH TÌM KIẾM
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                placeholder = { Text("Tìm kiếm sản phẩm...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Xóa", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AdminPrimaryColor,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            if (filteredProducts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (searchText.isEmpty()) "Kho hàng trống" else "Không tìm thấy sản phẩm nào",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredProducts) { product ->
                        AdminProductRow(
                            product = product,
                            onEdit = {
                                navController.navigate("${Routes.ADD_EDIT_PRODUCT}?productId=${product.id}")
                            },
                            onDelete = { productViewModel.deleteProduct(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProductRow(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = AdminBgColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl, contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                // Dùng formatMoneyAdmin ở đây cho đồng bộ
                Text(formatMoneyAdmin(product.price), color = AdminPrimaryColor, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = AdminPrimaryColor)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.Red)
            }
        }
    }
}

// -----------------------------------------------------------
// PHẦN 3: FORM NHẬP LIỆU (CÓ DROPDOWN DANH MỤC)
// -----------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    navController: NavController,
    productId: String? = null,
    productViewModel: ProductViewModel = viewModel()
) {
    val context = LocalContext.current
    val existingProduct = if (productId != null) productViewModel.products.find { it.id == productId } else null

    var name by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // CẬP NHẬT: Danh sách danh mục trong Admin
    val categories = listOf("BÁNH MÌ", "BÁNH NGỌT", "BÁNH MẶN", "BÔNG LAN", "SANDWICH", "BÁNH BAO")

    var selectedCategory by remember { mutableStateOf("BÁNH MÌ") } // Mặc định cái đầu tiên

// ... phần còn lại giữ nguyên
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(existingProduct) {
        if (existingProduct != null) {
            name = existingProduct.name
            priceStr = existingProduct.price.toString()
            imageUrl = existingProduct.imageUrl
            description = existingProduct.description
            selectedCategory = if (existingProduct.category.isNotBlank()) existingProduct.category else "Khác"
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text(if (existingProduct != null) "Sửa sản phẩm" else "Thêm sản phẩm", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val inputColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AdminPrimaryColor,
                unfocusedBorderColor = Color.LightGray,
                focusedLabelColor = AdminPrimaryColor
            )
            val inputShape = RoundedCornerShape(12.dp)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Tên sản phẩm") }, modifier = Modifier.fillMaxWidth(),
                shape = inputShape, colors = inputColors
            )
            Spacer(Modifier.height(16.dp))

            // Menu chọn danh mục
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Danh mục") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = inputColors,
                    shape = inputShape,
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = priceStr, onValueChange = { priceStr = it },
                label = { Text("Giá (VNĐ)") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = inputShape, colors = inputColors
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = imageUrl, onValueChange = { imageUrl = it },
                label = { Text("Link ảnh (URL)") }, modifier = Modifier.fillMaxWidth(),
                shape = inputShape, colors = inputColors
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Mô tả") }, modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                shape = inputShape, colors = inputColors
            )
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    val price = priceStr.toIntOrNull()
                    if (name.isBlank() || price == null) {
                        Toast.makeText(context, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    productViewModel.saveProduct(
                        id = existingProduct?.id,
                        name = name,
                        price = price,
                        imageUrl = imageUrl,
                        description = description,
                        category = selectedCategory // Lưu danh mục
                    ) {
                        Toast.makeText(context, "Lưu thành công!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimaryColor)
            ) {
                Text(if (existingProduct != null) "LƯU SẢN PHẨM" else "THÊM MỚI", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -----------------------------------------------------------
// UTILS (ĐẶT Ở CUỐI FILE ADMINSCREEN.KT)
// -----------------------------------------------------------

fun formatDateAdmin(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatMoneyAdmin(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}
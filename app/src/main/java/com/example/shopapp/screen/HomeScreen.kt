package com.example.shopapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.shopapp.model.Product
import com.example.shopapp.nav.Routes
import com.example.shopapp.viewmodel.CartViewModel
import com.example.shopapp.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    productViewModel: ProductViewModel = viewModel()
) {
    var showSearchBar by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    // Danh mục
    val categories = listOf("Tất cả", "BÁNH MÌ", "BÁNH NGỌT", "BÁNH MẶN", "BÔNG LAN", "SANDWICH", "BÁNH BAO")
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val allProducts = productViewModel.products

    // Logic lọc sản phẩm
    val filteredProducts = allProducts.filter { product ->
        val matchSearch = if (searchText.isBlank()) true else product.name.contains(searchText, ignoreCase = true)
        val matchCategory = if (selectedCategory == "Tất cả") true else product.category == selectedCategory
        matchSearch && matchCategory
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            "Bakery",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    actions = {
                        IconButton(onClick = { showSearchBar = !showSearchBar }) {
                            Icon(Icons.Default.Search, contentDescription = "Tìm kiếm", modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
                if (showSearchBar) {
                    OutlinedTextField(
                        value = searchText, onValueChange = { searchText = it },
                        placeholder = { Text("Tìm tên bánh...") },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. THANH DANH MỤC (Chips)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected, onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    category,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = null, shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            // Kiểm tra nếu không có sản phẩm
            if (filteredProducts.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Không tìm thấy bánh nào", color = Color.Gray)
                    }
                }
            } else {

                if (selectedCategory == "Tất cả") {
                    // === TAB "TẤT CẢ" (Giữ giao diện Hot + Mới) ===
                    val trendingProducts = filteredProducts.take(3)
                    val newArrivalsLimited = filteredProducts.drop(3).take(4)

                    // Section Bánh Hot
                    if (trendingProducts.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Bánh Hot",
                                onSeeAll = { navController.navigate("${Routes.ALL_PRODUCTS}/hot") }
                            )
                            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(trendingProducts) { product ->
                                    TrendingProductCard(product = product, onClick = { navController.navigate("${Routes.PRODUCT_DETAIL}/${product.id}") })
                                }
                            }
                        }
                    }

                    // Section Mới ra lò
                    if (newArrivalsLimited.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Mới ra lò",
                                onSeeAll = { navController.navigate("${Routes.ALL_PRODUCTS}/new") }
                            )
                        }
                        val rows = newArrivalsLimited.chunked(2)
                        items(rows) { rowItems ->
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                for (product in rowItems) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        NormalProductCard(product = product, onClick = { navController.navigate("${Routes.PRODUCT_DETAIL}/${product.id}") })
                                    }
                                }
                                if (rowItems.size < 2) Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                } else {
                    // === CHỌN DANH MỤC CỤ THỂ ===
                    item {
                        Text(
                            text = selectedCategory,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    val rows = filteredProducts.chunked(2)
                    items(rows) { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            for (product in rowItems) {
                                Box(modifier = Modifier.weight(1f)) {
                                    NormalProductCard(product = product, onClick = { navController.navigate("${Routes.PRODUCT_DETAIL}/${product.id}") })
                                }
                            }
                            if (rowItems.size < 2) Box(modifier = Modifier.weight(1f))
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------
// MÀN HÌNH XEM TẤT CẢ (Giữ nguyên logic)
// -----------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllProductsScreen(
    navController: NavController,
    listType: String,
    productViewModel: ProductViewModel = viewModel()
) {
    val allProducts = productViewModel.products
    val displayList = remember(listType, allProducts) {
        when (listType) {
            "hot" -> allProducts.take(3)
            "new" -> allProducts.drop(3)
            "all" -> allProducts
            else -> allProducts.filter { it.category == listType }
        }
    }

    val title = when (listType) {
        "hot" -> "Bánh Bán Chạy"
        "new" -> "Bánh Mới Ra Lò"
        else -> listType
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(padding)
        ) {
            items(displayList) { product ->
                NormalProductCard(
                    product = product,
                    onClick = { navController.navigate("${Routes.PRODUCT_DETAIL}/${product.id}") }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------
// UI COMPONENTS (Đã cập nhật màu)
// -----------------------------------------------------------------------

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(
            "Xem tất cả",
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onSeeAll() }
        )
    }
}

@Composable
fun TrendingProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(260.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            Box {
                AsyncImage(model = product.imageUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop)
                Surface(modifier = Modifier.align(Alignment.TopEnd).padding(8.dp), shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.9f)) {
                    Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("5.0", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = product.price.toVND(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
fun NormalProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box {
                AsyncImage(model = product.imageUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop)
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(text = product.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, minLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = product.price.toVND(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.tertiary)
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

fun Int.toVND(): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(this)
}
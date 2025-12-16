package com.example.shopapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.shopapp.model.CartItem
import com.example.shopapp.model.Product

class CartViewModel : ViewModel() {

    val cartItems = mutableStateListOf<CartItem>()

    //CẬP NHẬT: Thêm tham số quantityAmount
    fun addToCart(product: Product, quantityAmount: Int) {
        val index = cartItems.indexOfFirst { it.productId == product.id }

        if (index != -1) {
            // Đã có -> Cộng dồn số lượng
            val item = cartItems[index]
            cartItems[index] = item.copy(quantity = item.quantity + quantityAmount)
        } else {
            // Chưa có -> Thêm mới với số lượng đã chọn
            cartItems.add(
                CartItem(
                    productId = product.id,
                    name = product.name,
                    price = product.price,
                    quantity = quantityAmount, // Sử dụng số lượng người dùng chọn
                    imageUrl = product.imageUrl
                )
            )
        }
    }

    // Các hàm khác giữ nguyên
    fun increase(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            cartItems[index] = item.copy(quantity = item.quantity + 1)
        }
    }

    fun decrease(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            if (item.quantity > 1) {
                cartItems[index] = item.copy(quantity = item.quantity - 1)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    fun remove(item: CartItem) {
        cartItems.remove(item)
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun getTotalPrice(): Int {
        return cartItems.sumOf { it.price * it.quantity }
    }
}
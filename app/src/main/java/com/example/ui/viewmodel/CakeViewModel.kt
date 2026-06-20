package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    DETAIL,
    CART,
    TRACKING,
    ORDER_HISTORY
}

data class CartItemUiModel(
    val cake: CakeEntity,
    val quantity: Int,
    val subtotal: Double
)

class CakeViewModel(application: Application) : AndroidViewModel(application) {

    private val cakeDao = AppDatabase.getDatabase(application).cakeDao()
    private val repository = CakeRepository(cakeDao)

    // Screen navigation state
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Detail screen selection
    private val _selectedCakeId = MutableStateFlow<Int?>(null)
    val selectedCakeId: StateFlow<Int?> = _selectedCakeId.asStateFlow()

    // DB state
    val cakes: StateFlow<List<CakeEntity>> = repository.allCakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestOrder: StateFlow<OrderEntity?> = repository.latestOrder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val orderHistory: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart detailed flow (joined with cake info)
    val cartUiState: StateFlow<List<CartItemUiModel>> = combine(
        repository.allCartItems,
        repository.allCakes
    ) { cartItems, cakesList ->
        cartItems.mapNotNull { cartItem ->
            val cake = cakesList.find { it.id == cartItem.cakeId }
            if (cake != null) {
                CartItemUiModel(
                    cake = cake,
                    quantity = cartItem.quantity,
                    subtotal = cake.price * cartItem.quantity
                )
            } else null
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartTotal: StateFlow<Double> = cartUiState.map { items ->
        items.sumOf { it.subtotal }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Live rating submission updates
    private val _selectedCakeReviews = MutableStateFlow<List<ReviewEntity>>(emptyList())
    val selectedCakeReviews: StateFlow<List<ReviewEntity>> = _selectedCakeReviews.asStateFlow()

    init {
        // Prepare local DB cakes on startup
        viewModelScope.launch {
            repository.prepopulateDatabaseIfEmpty()
        }

        // Listen for detail updates to reload reviews
        viewModelScope.launch {
            selectedCakeId.collect { cakeId ->
                if (cakeId != null) {
                    repository.getReviews(cakeId).collect { reviews ->
                        _selectedCakeReviews.value = reviews
                    }
                }
            }
        }

        // Auto track latest active order on launch if any exists incomplete
        viewModelScope.launch {
            latestOrder.collect { order ->
                if (order != null && order.trackingStatus != "DELIVERED") {
                    // Check if simulation already in progress, handle updates
                }
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectCake(cakeId: Int) {
        _selectedCakeId.value = cakeId
        navigateTo(Screen.DETAIL)
    }

    fun addToCart(cakeId: Int, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(cakeId, quantity)
        }
    }

    fun updateCartQuantity(cakeId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cakeId, quantity)
        }
    }

    fun removeFromCart(cakeId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cakeId)
        }
    }

    fun addReview(cakeId: Int, username: String, rating: Int, text: String) {
        viewModelScope.launch {
            val review = ReviewEntity(
                cakeId = cakeId,
                username = username.ifBlank { "Valued Guest" },
                rating = rating.coerceIn(1, 5),
                reviewText = text
            )
            repository.addReview(review)
            // Reload manually
            repository.getReviews(cakeId).first().let {
                _selectedCakeReviews.value = it
            }
        }
    }

    // Checkout and initiate real-time tracking simulation
    fun checkout(
        paymentMethod: String,
        accountNumber: String,
        deliveryAddress: String,
        onSuccess: (orderId: Int) -> Unit
    ) {
        viewModelScope.launch {
            val items = cartUiState.value
            if (items.isEmpty()) return@launch

            val cakeSummary = items.joinToString(", ") { "${it.cake.name} (x${it.quantity})" }
            val amount = cartTotal.value

            val newOrder = OrderEntity(
                cakeNames = cakeSummary,
                totalAmount = amount,
                paymentMethod = paymentMethod,
                paymentAccountNumber = accountNumber,
                deliveryAddress = deliveryAddress,
                trackingStatus = "PLACED"
            )

            val orderId = repository.placeOrder(newOrder).toInt()
            repository.clearCart()
            navigateTo(Screen.TRACKING)
            onSuccess(orderId)

            // Start simulated real-time courier tracking updates
            simulateOrderTracking(orderId)
        }
    }

    private fun simulateOrderTracking(orderId: Int) {
        viewModelScope.launch {
            // Step 1: PLACED
            delay(10000) // 10 seconds before preparation starts

            // Step 2: PREPARING
            repository.updateOrderStatus(orderId, "PREPARING")
            delay(12000) // 12 seconds in kitchen

            // Step 3: BAKED
            repository.updateOrderStatus(orderId, "BAKED")
            delay(12000) // 12 seconds cooling + dispatching

            // Step 4: DELIVERY_ON_THE_WAY
            repository.updateOrderStatus(orderId, "DELIVERY_ON_THE_WAY")
            delay(15000) // 15 seconds driving on Lahore/Karachi roads

            // Step 5: DELIVERED
            repository.updateOrderStatus(orderId, "DELIVERED")
        }
    }
}

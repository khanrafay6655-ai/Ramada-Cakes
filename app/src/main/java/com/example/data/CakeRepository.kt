package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CakeRepository(private val cakeDao: CakeDao) {

    val allCakes: Flow<List<CakeEntity>> = cakeDao.getAllCakes()
    val allCartItems: Flow<List<CartItemEntity>> = cakeDao.getCartItems()
    val latestOrder: Flow<OrderEntity?> = cakeDao.getLatestOrder()
    val allOrders: Flow<List<OrderEntity>> = cakeDao.getAllOrders()

    suspend fun getCakeById(id: Int): CakeEntity? {
        return cakeDao.getCakeById(id)
    }

    fun getReviews(cakeId: Int): Flow<List<ReviewEntity>> {
        return cakeDao.getReviewsForCake(cakeId)
    }

    suspend fun addReview(review: ReviewEntity) {
        cakeDao.insertReview(review)
        // Also compute and update the cake's overall average rating on addition
        val updatedReviews = cakeDao.getReviewsForCake(review.cakeId).first()
        if (updatedReviews.isNotEmpty()) {
            val average = updatedReviews.map { it.rating }.average()
            // Format to 1 decimal place
            val roundedAverage = Math.round(average * 10.0) / 10.0
            cakeDao.updateCakeRating(review.cakeId, roundedAverage)
        }
    }

    suspend fun addToCart(cakeId: Int, quantity: Int = 1) {
        val existing = cakeDao.getCartItemById(cakeId)
        if (existing != null) {
            cakeDao.insertCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cakeDao.insertCartItem(CartItemEntity(cakeId, quantity))
        }
    }

    suspend fun updateCartQuantity(cakeId: Int, quantity: Int) {
        if (quantity <= 0) {
            cakeDao.deleteCartItem(cakeId)
        } else {
            cakeDao.insertCartItem(CartItemEntity(cakeId, quantity))
        }
    }

    suspend fun removeFromCart(cakeId: Int) {
        cakeDao.deleteCartItem(cakeId)
    }

    suspend fun clearCart() {
        cakeDao.clearCart()
    }

    suspend fun placeOrder(order: OrderEntity): Long {
        return cakeDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        cakeDao.updateOrderStatus(orderId, status, System.currentTimeMillis())
    }

    suspend fun prepopulateDatabaseIfEmpty() {
        val currentCakes = allCakes.first()
        if (currentCakes.isEmpty()) {
            val defaultCakes = listOf(
                CakeEntity(
                    id = 1,
                    name = "Red Velvet Wyndham Signature",
                    description = "Ramada's legendary layered cake with velvety red-velvet sponge, fresh premium cream cheese frosting, and a light chocolate undertone.",
                    price = 3800.0,
                    rating = 4.9,
                    category = "Signature",
                    imageResName = "red_velvet"
                ),
                CakeEntity(
                    id = 2,
                    name = "Belgian Chocolate Truffle",
                    description = "Decadent dark Belgian chocolate sponge layered with rich whipped chocolate ganache and premium truffle glaze.",
                    price = 4200.0,
                    rating = 4.8,
                    category = "Luxury Choco",
                    imageResName = "chocolate_truffle"
                ),
                CakeEntity(
                    id = 3,
                    name = "Traditional Cardamom Rose Cake",
                    description = "A classic Pakistani fusion of cardamon cardamom-infused sponge, premium rosewater syrup wash, and light sweet milk-cream frosting.",
                    price = 3200.0,
                    rating = 4.7,
                    category = "Traditional",
                    imageResName = "cardamom_rose"
                ),
                CakeEntity(
                    id = 4,
                    name = "Mango Ritz Mousse Cake",
                    description = "Light airy biscuit base layered with sweet Sindhri mango puree, premium fresh cream, and delicate mousse swirls.",
                    price = 3500.0,
                    rating = 4.6,
                    category = "Fruity",
                    imageResName = "mango_mousse"
                ),
                CakeEntity(
                    id = 5,
                    name = "Pistachio Praline Gateau",
                    description = "Rich roasted pistachio meal batter layered with crunchy almond praline, soft buttery cream, and elegant spun gold sugar.",
                    price = 4500.0,
                    rating = 4.9,
                    category = "Signature",
                    imageResName = "pistachio_gateau"
                ),
                CakeEntity(
                    id = 6,
                    name = "Caramel Pecan Crunch",
                    description = "Flacid buttery vanilla bean cake with a pool of warm salted caramel filling and crisp butter-toasted caramelized pecans.",
                    price = 3900.0,
                    rating = 4.8,
                    category = "Specialty",
                    imageResName = "caramel_pecan"
                )
            )
            cakeDao.insertCakes(defaultCakes)

            // Also pre-populate reviews to make it look highly authentic
            val defaultReviews = listOf(
                ReviewEntity(cakeId = 1, username = "Ayesha Khan", rating = 5, reviewText = "Absolute perfection! Ordered for my anniversary at Ramada Karachi. The cream cheese frosting is unreal."),
                ReviewEntity(cakeId = 1, username = "Bilal Siddiqui", rating = 4, reviewText = "Highly recommended. Very moist and perfectly matches the luxury brand vibe."),
                ReviewEntity(cakeId = 2, username = "Zainab Shah", rating = 5, reviewText = "If you are a chocolate enthusiast, this is the Holy Grail. Super rich Belgian flavor!"),
                ReviewEntity(cakeId = 3, username = "Muhammad Ali", rating = 5, reviewText = "Unbelievable cardamom aroma. A beautiful Pakistani fusion cake! Best accompanied with high tea."),
                ReviewEntity(cakeId = 4, username = "Sara Ahmed", rating = 4, reviewText = "Fresh, light and fruity. Best cake for hot summers in Lahore!"),
                ReviewEntity(cakeId = 5, username = "Dr. Faizan", rating = 5, reviewText = "The crunch from the praline combined with pistachio is exceptional. Premium quality!")
            )
            for (rev in defaultReviews) {
                cakeDao.insertReview(rev)
            }
        }
    }
}

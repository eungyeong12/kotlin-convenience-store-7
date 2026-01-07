package store.domain

data class ProductToBuy(
    val name: String,
    val quantity: Int
) {
    fun increaseQuantity(): ProductToBuy {
        return this.copy(quantity = quantity + 1)
    }

    fun decreaseQuantity(count: Int): ProductToBuy {
        return this.copy(quantity = quantity - count)
    }
}
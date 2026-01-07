package store.domain

class ProductToBuy(
    val name: String,
    private var _quantity: Int
) {
    val quantity get() = _quantity

    fun increaseQuantity() {
        _quantity++
    }

    fun decreaseQuantity(count: Int) {
        _quantity -= count
    }
}
package store.domain

class Receipt(
    val purchasedProducts: List<Product>,
    val presents: List<Product>,
    val totalQuantity: Int,
    val totalPrice: Int,
    val eventDiscount: Int,
    val membershipDiscount: Int,
    val finalPrice: Int
) {

    companion object {
        fun from(products: List<Product>, productsToBuy: List<ProductToBuy>, presents: List<Product>, membership: Boolean): Receipt {
            val purchasedProducts = productsToBuy.map {
                val product = products.firstOrNull { product -> product.name == it.name }
                requireNotNull(product) { "[ERROR] 상품이 존재하지 않습니다." }
                Product(it.name, product.price * it.quantity, it.quantity, )
            }
            val totalQuantity = purchasedProducts.sumOf { it.quantity }
            val totalPrice = purchasedProducts.sumOf { it.price }
            val eventDiscount = presents.sumOf { it.price }
            val membershipDiscount = when (membership) {
                true -> minOf(8000,
                    purchasedProducts.filter{ presents.firstOrNull { present -> present.name == it.name } == null }
                        .sumOf { it.price } * 30 / 100
                )
                false -> 0
            }
            val finalPrice = totalPrice - eventDiscount - membershipDiscount
            return Receipt(purchasedProducts, presents, totalQuantity, totalPrice, eventDiscount, membershipDiscount, finalPrice)
        }
    }
}
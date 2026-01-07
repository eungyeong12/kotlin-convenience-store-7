package store.domain

import store.parser.Parser.parseToNumber
import store.parser.Parser.splitByDelimiter

class Product(
    val name: String,
    val price: Int,
    private var _quantity: Int,
    val promotion: String = ""
) {
    val quantity get() = _quantity

    fun decreaseQuantity(count: Int) {
        _quantity -= count
    }

    fun haveStock(number: Int) = _quantity >= number

    companion object {
        fun from(input: String): Product {
            val (name, price, quantity, promotion) = splitByDelimiter(input, ',')
            return Product(
                name,
                parseToNumber(price),
                parseToNumber(quantity),
                promotion.replace("null", "")
            )
        }
    }
}
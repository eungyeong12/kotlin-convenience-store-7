package store.domain

import store.parser.Parser.parseToNumber
import store.parser.Parser.splitByDelimiter

data class Product(
    val name: String,
    val price: Int,
    val quantity: Int,
    val promotion: String
) {

    fun haveStock(number: Int) = quantity >= number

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
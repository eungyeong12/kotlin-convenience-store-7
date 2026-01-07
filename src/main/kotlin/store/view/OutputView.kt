package store.view

import store.domain.Product
import java.text.DecimalFormat

object OutputView {
    private val decimalFormat = DecimalFormat("#,###")

    fun printProducts(products: List<Product>) {
        println("안녕하세요. W편의점입니다.")
        println("현재 보유하고 있는 상품입니다.")
        println()
        println(products.joinToString("\n") {
            "- ${it.name} ${decimalFormat.format(it.price)}원 ${if (it.quantity == 0) "재고 없음" else "${it.quantity}개"} ${it.promotion}"
        })
    }

    fun printErrorMessage(errorMessage: String) {
        println()
        println(errorMessage)
        println()
    }
}
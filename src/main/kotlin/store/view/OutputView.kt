package store.view

import store.domain.Product
import store.domain.Receipt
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

    fun printReceipt(receipt: Receipt) {
        val purchasedProducts = receipt.purchasedProducts
        val presents = receipt.presents
        val totalQuantity = receipt.totalQuantity
        val totalPrice = receipt.totalPrice
        val eventDiscount = receipt.eventDiscount
        val membershipDiscount = receipt.membershipDiscount
        val finalPrice = receipt.finalPrice
        println()
        println("===========W 편의점=============")
        println("상품명\t\t수량\t금액")
        println(purchasedProducts.joinToString("\n") {
            "${it.name}\t\t${decimalFormat.format(it.quantity)}\t${decimalFormat.format(it.price)}"
        })
        println("===========증\t정=============")
        println(presents.joinToString("\n") {
            "${it.name}\t\t${decimalFormat.format(it.quantity)}"
        })
        println("==============================")
        println("총구매액\t\t${decimalFormat.format(totalQuantity)}\t${decimalFormat.format(totalPrice)}")
        println("행사할인\t\t\t-${decimalFormat.format(eventDiscount)}")
        println("멤버십할인\t\t\t-${decimalFormat.format(membershipDiscount)}")
        println("내실돈\t\t\t ${decimalFormat.format(finalPrice)}")
    }

    fun printErrorMessage(errorMessage: String) {
        println()
        println(errorMessage)
        println()
    }
}
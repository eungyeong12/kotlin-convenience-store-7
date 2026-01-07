package store.controller

import store.domain.Product
import store.domain.ProductToBuy
import store.domain.Promotion
import store.domain.Receipt
import store.exception.ErrorMessage
import store.parser.Parser.parseToNumber
import store.parser.Parser.splitByDelimiter
import store.util.FileReader.readFile
import store.validator.Validator.validateNotBlank
import store.view.InputView
import store.view.OutputView

class ConvenienceStoreController {

    val products = getFileContents("products.md")
        .map { Product.from(it) }.toMutableList()
    val promotions = getFileContents("promotions.md")
        .map { Promotion.from(it) }.toMutableList()

    fun run() {
        start()
    }

    private fun start() {
        while (true) {
            OutputView.printProducts(products)
            val productsToBuy = getProductsToBuy()
            val present = mutableListOf<Product>()
            startPromotionPayment(productsToBuy, present)
            val membership = getMembership()
            val receipt = Receipt.from(products, productsToBuy, present, membership)
            OutputView.printReceipt(receipt)
            return
        }
    }

    private fun startPromotionPayment(productsToBuy: List<ProductToBuy>, present: MutableList<Product>) {
        productsToBuy.forEach { productToBuy ->
            val promotionProduct = products.firstOrNull { product -> product.name == productToBuy.name && promotions.isNotEmpty() }
            val generalProduct = products.firstOrNull { product -> product.name == productToBuy.name && promotions.isEmpty() }
            if (promotionProduct != null) {
                val promotion = promotions.firstOrNull { promotion -> promotion.name == promotionProduct.promotion }
                if (promotion != null) {
                    var promotionQuantity = promotion.getPromotionQuantity(productToBuy.quantity)
                    if (promotion.ableToBenefit(productToBuy.quantity, promotionProduct.quantity)) {
                        val addQuantity = getAddQuantity(productToBuy.name)
                        if (addQuantity == "Y") {
                            productToBuy.increaseQuantity()
                        }
                        promotionQuantity = promotion.getPromotionQuantity(productToBuy.quantity)
                    }
                    if (promotionProduct.quantity > productToBuy.quantity) {
                        val fullPricePayment = getFullPricePayment(productToBuy.name, productToBuy.quantity)
                        if (fullPricePayment == "N") {
                            val generalQuantity = productToBuy.quantity - promotionProduct.quantity + promotion.getNotPromotionQuantity(promotionProduct.quantity)
                            productToBuy.decreaseQuantity(generalQuantity)
                            promotionQuantity = promotion.getPromotionQuantity(productToBuy.quantity)
                        }
                        if (fullPricePayment == "Y") {
                            promotionQuantity = promotion.getPromotionQuantity(promotionProduct.quantity)
                        }
                    }
                    present.add(Product(productToBuy.name, promotionQuantity, promotionQuantity * promotionProduct.price))
                    promotionProduct.decreaseQuantity(promotionQuantity)
                    generalProduct?.decreaseQuantity(productToBuy.quantity - promotionQuantity)
                }
            }
        }
    }

    private fun getMembership(): Boolean =
        executeWithRetry(
            { println("\n멤버십 할인을 받으시겠습니까? (Y/N)") },
        ) {
            val input = readYOrNInput()
            input == "Y"
        }

    private fun getFullPricePayment(name: String, quantity: Int): String =
        executeWithRetry(
            { println("\n현재 $name ${quantity}개는 프로모션 할인이 적용되지 않습니다. 그래도 구매하시겠습니까? (Y/N)") },
        ) {
            readYOrNInput()
        }

    private fun getAddQuantity(name: String): String =
        executeWithRetry(
            { println("\n현재 ${name}은(는) 1개를 무료로 더 받을 수 있습니다. 추가하시겠습니까? (Y/N)") },
        ) {
            readYOrNInput()
        }

    private fun getProductsToBuy(): List<ProductToBuy> =
        executeWithRetry(
            { println("\n구매하실 상품명과 수량을 입력해 주세요. (예: [사이다-2],[감자칩-1])\n" +
                    "[콜라-10]") },
        ) {
            val input = readNotBlankInput()
            val productsInput = splitByDelimiter(input, ',')
            productsInput.map {
                require(it.startsWith("[") && it.endsWith("]")) {
                    "[ERROR] 올바르지 않은 형식으로 입력했습니다. 다시 입력해 주세요."
                }
                val tokens = splitByDelimiter(it.substringAfter("[").substringBefore("]"), '-')
                require(tokens.size == 2) {
                    "[ERROR] 올바르지 않은 형식으로 입력했습니다. 다시 입력해 주세요."
                }
                val nameInput = tokens[0]
                val quantityInput = tokens[1]
                val product = products.firstOrNull { product -> product.name == nameInput }
                require(product != null) {
                    "[ERROR] 존재하지 않는 상품입니다. 다시 입력해 주세요."
                }
                val quantity = parseToNumber(quantityInput)
                require(quantity >= 1) { "[ERROR] 구매할 수량은 1개 이상이어야 합니다. 다시 입력해 주세요." }
                val promotionProduct = products.firstOrNull { product -> product.name == nameInput && promotions.isNotEmpty() }
                val generalProduct = products.firstOrNull { product -> product.name == quantityInput && promotions.isEmpty() }
                val stock = promotionProduct?.quantity?.plus(generalProduct?.quantity ?: 0) ?: 0
                require(stock < quantity) { "[ERROR] 재고 수량을 초과하여 구매할 수 없습니다. 다시 입력해 주세요." }
                ProductToBuy(nameInput, quantity)
            }
        }

    private fun getFileContents(fileName: String): List<String> {
        return readFile(fileName)
            .split("\n")
            .filterIndexed { index,_ -> index != 0 }
            .filter { it.isNotBlank() }
    }

    private fun <T> executeWithRetry(prompt: () -> Unit, block: () -> T): T {
        while (true) {
            try {
                prompt()
                return block()
            } catch (e: IllegalArgumentException) {
                OutputView.printErrorMessage(e.message.toString())
            }
        }
    }

    private fun readYOrNInput(): String {
        val input = readNotBlankInput()
        require(input == "Y" || input == "N") { ErrorMessage.Y_OR_N.errorMessage }
        return input
    }

    private fun readNotBlankInput(): String {
        val input = InputView.readInput()
        validateNotBlank(input)
        return input
    }
}
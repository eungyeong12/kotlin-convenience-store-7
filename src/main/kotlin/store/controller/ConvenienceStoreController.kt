package store.controller

import store.domain.Product
import store.domain.ProductToBuy
import store.domain.Promotion
import store.exception.ErrorMessage
import store.parser.Parser.parseToNumber
import store.parser.Parser.splitByDelimiter
import store.util.FileReader.readFile
import store.validator.Validator.validateNotBlank
import store.view.InputView
import store.view.OutputView

class ConvenienceStoreController {

    fun run() {
        val products = getFileContents("products.md")
            .map { Product.from(it) }
        val promotions = getFileContents("promotions.md")
            .map { Promotion.from(it) }
        start(products, promotions)
    }

    private fun start(products: List<Product>, promotions: List<Promotion>) {
        while (true) {
            OutputView.printProducts(products)
            val productsToBuy = getProductsToBuy(products)
            return
        }
    }

    private fun getProductsToBuy(products: List<Product>): List<ProductToBuy> =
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
                require(product.haveStock(quantity)) { "[ERROR] 재고 수량을 초과하여 구매할 수 없습니다. 다시 입력해 주세요." }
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
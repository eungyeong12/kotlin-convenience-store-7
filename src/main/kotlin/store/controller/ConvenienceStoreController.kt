package store.controller

import store.domain.Product
import store.domain.Promotion
import store.exception.ErrorMessage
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
            return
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
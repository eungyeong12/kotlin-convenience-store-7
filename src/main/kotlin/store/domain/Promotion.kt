package store.domain

import camp.nextstep.edu.missionutils.DateTimes
import store.parser.Parser.parseToNumber
import store.parser.Parser.splitByDelimiter
import java.time.LocalDate

data class Promotion(
    val name: String,
    val buy: Int,
    val get: Int,
    val startDate: LocalDate,
    val endDate: LocalDate
) {

    fun ableToBenefit(quantity: Int, stock: Int): Boolean {
        if (!isValid()) return false
        when {
            buy == 1 && get == 1 -> {
                return quantity % 2 == 1 && quantity + 1 <= stock
            }
            buy == 2 && get == 1 -> {
                return quantity % 3 == 2 && quantity + 1 <= stock
            }
        }
        return false
    }

    fun getPromotionQuantity(quantity: Int): Int {
        if (!isValid()) return 0
        when {
            buy == 1 && get == 1 -> {
                return quantity / 2
            }
            buy == 2 && get == 1 -> {
                return quantity / 3
            }
        }
        return 0
    }

    fun getNotPromotionQuantity(quantity: Int): Int {
        if (!isValid()) return quantity
        when {
            buy == 1 && get == 1 -> {
                return quantity % 2
            }
            buy == 2 && get == 1 -> {
                return quantity % 3
            }
        }
        return quantity
    }

    private fun isValid(): Boolean {
        val now = DateTimes.now().toLocalDate()
        return now.isAfter(startDate) && now.isBefore(endDate)
    }

    companion object {
        fun from(input: String): Promotion {
            val (name, buy, get, startDate, endDate) = splitByDelimiter(input, ',')
            return Promotion(
                name,
                parseToNumber(buy),
                parseToNumber(get),
                LocalDate.parse(startDate),
                LocalDate.parse(endDate)
            )
        }
    }
}
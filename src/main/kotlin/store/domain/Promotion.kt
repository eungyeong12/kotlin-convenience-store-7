package store.domain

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
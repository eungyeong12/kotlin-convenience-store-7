package store.util

import store.exception.ErrorMessage
import java.io.BufferedReader
import java.io.InputStreamReader

object FileReader {

    fun readFile(fileName: String): String {
        val inputStream = Thread.currentThread().contextClassLoader.getResourceAsStream(fileName)
        requireNotNull(inputStream) { ErrorMessage.UNABLE_TO_READ_FILE.errorMessage }
        return BufferedReader(InputStreamReader(inputStream)).use { reader ->
            reader.readText()
        }
    }
}
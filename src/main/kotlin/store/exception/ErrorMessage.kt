package store.exception

enum class ErrorMessage(val message: String) {
    BLANK_INPUT("입력이 비어 있습니다."),
    NOT_NUMBER("숫자가 아닙니다."),
    Y_OR_N("Y 또는 N을 입력해 주세요."),
    UNABLE_TO_READ_FILE("읽을 수 없는 파일입니다.");

    val errorMessage: String get() = "[ERROR] $message"
}
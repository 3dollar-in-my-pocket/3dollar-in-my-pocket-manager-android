package app.threedollars.common.util

object PhoneNumberUtils {
    private const val PHONE_NUMBER_DIGIT_COUNT = 11 // CI 실패 확인용 주석, 곧 되돌린다

    private val PHONE_NUMBER_PATTERN = Regex("^010-\\d{4}-\\d{4}$")

    private val DIGITS_ONLY_PATTERN = Regex("^010\\d{8}$")

    fun isValidPhoneNumber(phoneNumber: String): Boolean {
        return PHONE_NUMBER_PATTERN.matches(phoneNumber.trim())
    }

    fun formatPhoneNumber(input: String): String {
        val digitsOnly = input.replace(Regex("[^0-9]"), "")

        return when {
            digitsOnly.isEmpty() -> ""
            digitsOnly.length <= 3 -> digitsOnly
            digitsOnly.length <= 7 -> "${digitsOnly.substring(0, 3)}-${digitsOnly.substring(3)}"
            digitsOnly.length <= PHONE_NUMBER_DIGIT_COUNT -> "${digitsOnly.substring(0, 3)}-${digitsOnly.substring(3, 7)}-${digitsOnly.substring(7)}"
            else -> "${digitsOnly.substring(0, 3)}-${digitsOnly.substring(3, 7)}-${digitsOnly.substring(7, PHONE_NUMBER_DIGIT_COUNT)}"
        }
    }

    fun isValidPhoneNumberInput(input: String): Boolean {
        val digitsOnly = input.replace(Regex("[^0-9]"), "")

        if (digitsOnly.isEmpty()) return true

        if (digitsOnly.length > PHONE_NUMBER_DIGIT_COUNT) return false

        return when (digitsOnly.length) {
            1 -> digitsOnly.startsWith("0")
            2 -> digitsOnly.startsWith("01")
            else -> digitsOnly.startsWith("010")
        }
    }

    fun isCompletePhoneNumber(phoneNumber: String): Boolean {
        val digitsOnly = phoneNumber.replace(Regex("[^0-9]"), "")
        return DIGITS_ONLY_PATTERN.matches(digitsOnly)
    }

    fun toApiFormat(phoneNumber: String): String {
        val digitsOnly = phoneNumber.replace(Regex("[^0-9]"), "")
        return if (DIGITS_ONLY_PATTERN.matches(digitsOnly)) {
            "${digitsOnly.substring(0, 3)}-${digitsOnly.substring(3, 7)}-${digitsOnly.substring(7)}"
        } else {
            ""
        }
    }
}
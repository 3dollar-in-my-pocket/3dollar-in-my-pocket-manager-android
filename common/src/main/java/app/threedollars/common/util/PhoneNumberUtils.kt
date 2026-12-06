package app.threedollars.common.util

object PhoneNumberUtils {

    private enum class ContactNumberType(val groupLengths: List<List<Int>>) {
        MOBILE(listOf(listOf(3, 4, 4))),
        SEOUL(listOf(listOf(2, 3, 4), listOf(2, 4, 4))),
        AREA(listOf(listOf(3, 3, 4), listOf(3, 4, 4))),
        SAFE(listOf(listOf(4, 4, 4))),
        REPRESENTATIVE(listOf(listOf(4, 4))),
        ;

        val maxDigits: Int get() = groupLengths.maxOf { it.sum() }

        fun isComplete(digitCount: Int): Boolean = groupLengths.any { it.sum() == digitCount }

        fun groupsFor(digitCount: Int): List<Int> =
            groupLengths.firstOrNull { it.sum() >= digitCount } ?: groupLengths.last()
    }

    private fun String.digitsOnly(): String = filter(Char::isDigit)

    private fun typeOf(digits: String): ContactNumberType? = when {
        digits.startsWith("02") -> ContactNumberType.SEOUL
        digits.startsWith("050") -> ContactNumberType.SAFE
        digits.startsWith("01") -> ContactNumberType.MOBILE
        digits.length >= 2 && digits[0] == '0' && digits[1] in AREA_SECOND_DIGITS -> ContactNumberType.AREA
        digits.length >= 2 && digits[0] == '1' && digits[1] in REPRESENTATIVE_SECOND_DIGITS -> ContactNumberType.REPRESENTATIVE
        else -> null
    }

    private fun isValidPrefix(digits: String): Boolean = when (digits.length) {
        0 -> true
        1 -> digits[0] == '0' || digits[0] == '1'
        else -> typeOf(digits) != null
    }

    fun isValidPhoneNumberInput(input: String): Boolean {
        val digits = input.digitsOnly()
        val type = typeOf(digits)
        return isValidPrefix(digits) && (type == null || digits.length <= type.maxDigits)
    }

    fun isValidPhoneNumber(phoneNumber: String): Boolean =
        isCompletePhoneNumber(phoneNumber) && phoneNumber.trim() == formatPhoneNumber(phoneNumber)

    fun isCompletePhoneNumber(phoneNumber: String): Boolean {
        val digits = phoneNumber.digitsOnly()
        return typeOf(digits)?.isComplete(digits.length) == true
    }

    fun formatPhoneNumber(input: String): String {
        val digits = input.digitsOnly()
        val type = typeOf(digits) ?: return digits
        val limited = digits.take(type.maxDigits)
        return splitByGroups(limited, type.groupsFor(limited.length))
    }

    fun toApiFormat(phoneNumber: String): String =
        if (isCompletePhoneNumber(phoneNumber)) formatPhoneNumber(phoneNumber) else ""

    private fun splitByGroups(digits: String, groups: List<Int>): String {
        val parts = mutableListOf<String>()
        var start = 0
        groups.forEachIndexed { index, length ->
            if (start >= digits.length) return@forEachIndexed
            val end = if (index == groups.lastIndex) digits.length else minOf(start + length, digits.length)
            parts += digits.substring(start, end)
            start = end
        }
        return parts.joinToString("-")
    }

    private val REPRESENTATIVE_SECOND_DIGITS = setOf('5', '6', '8')
    private val AREA_SECOND_DIGITS = '3'..'8'
}

package app.threedollars.manager.sign.viewmodel

enum class RegistrationStatus {
    APPROVED,
    WAITING,
    REJECTED,
    UNKNOWN,
    ;

    companion object {
        const val POLLING_INTERVAL_MILLIS = 30_000L

        fun fromAccountResponseCode(code: String?): RegistrationStatus = when (code) {
            "200" -> APPROVED
            "403" -> WAITING
            "404" -> REJECTED
            else -> UNKNOWN
        }
    }
}

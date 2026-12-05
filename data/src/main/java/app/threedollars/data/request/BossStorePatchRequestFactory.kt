package app.threedollars.data.request

internal fun accountNumbersRequestOf(
    accountNumber: String?,
    accountHolder: String?,
    accountBank: String?,
): List<AccountNumberRequest>? =
    if (accountNumber != null && accountHolder != null && accountBank != null) {
        listOf(
            AccountNumberRequest(
                accountNumber = accountNumber,
                accountHolder = accountHolder,
                bank = accountBank,
            )
        )
    } else {
        null
    }

internal fun contactNumbersRequestOf(contactNumber: String?): List<ContactNumberRequest>? =
    when {
        contactNumber == null -> null
        contactNumber.isEmpty() -> emptyList()
        else -> listOf(ContactNumberRequest(number = contactNumber, description = "string"))
    }

internal fun deleteAccountNumbersRequest(): BossStoreRequest =
    BossStoreRequest(accountNumbers = emptyList())

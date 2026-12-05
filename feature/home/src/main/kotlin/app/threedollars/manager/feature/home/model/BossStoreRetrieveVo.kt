package app.threedollars.manager.feature.home.model

internal data class BossStoreRetrieveVo(
    val bossStoreId: String = "",
    val openStatus: OpenStatusVo = OpenStatusVo(),
    val location: LocationVo? = null,
)

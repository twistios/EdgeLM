package ai.edgelm.service

internal object GenerationLimitPolicy {
    const val DEFAULT_BASE_LIMIT = 512

    fun parsePositiveLimit(value: String): Int? =
        value.toIntOrNull()?.takeIf { it > 0 }

    fun normalizeBaseLimit(value: Int): Int =
        value.takeIf { it > 0 } ?: DEFAULT_BASE_LIMIT

    fun canSetBaseLimit(callingUid: Int, runtimeUid: Int): Boolean = callingUid == runtimeUid

    fun showGenerationLimitSetting(simpleMode: Boolean): Boolean = !simpleMode

    fun resolveLimit(
        baseLimit: Int,
        sessionLimit: Int?,
        turnLimit: Int?,
        remainingContext: Int,
    ): Int {
        require(baseLimit > 0) { "Base generation limit must be positive" }
        require(sessionLimit == null || sessionLimit > 0) { "Session generation limit must be positive" }
        require(turnLimit == null || turnLimit > 0) { "Turn generation limit must be positive" }
        require(remainingContext >= 0) { "Remaining context budget cannot be negative" }

        val sessionCeiling = minOf(baseLimit, sessionLimit ?: baseLimit)
        val requested = turnLimit ?: sessionCeiling
        return minOf(requested, sessionCeiling, remainingContext)
    }
}

internal class GenerationLimitSettings(
    private val readStoredValue: (defaultValue: Int) -> Int,
    private val persistValue: (Int) -> Unit,
) {
    fun load(): Int = GenerationLimitPolicy.normalizeBaseLimit(
        readStoredValue(GenerationLimitPolicy.DEFAULT_BASE_LIMIT),
    )

    fun save(value: Int): Boolean {
        if (value <= 0) return false
        persistValue(value)
        return true
    }
}
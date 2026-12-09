package ai.edgelm.service

import java.util.concurrent.ConcurrentHashMap

internal class SessionGenerationLimitRegistry {
    private data class SessionKey(val uid: Int, val sessionId: String)

    private val limits = ConcurrentHashMap<SessionKey, Int>()

    fun set(uid: Int, sessionId: String, maxTokens: Int?) {
        require(sessionId.isNotBlank()) { "sessionId must not be blank" }
        require(maxTokens == null || maxTokens > 0) { "Session generation limit must be positive" }

        val key = SessionKey(uid, sessionId)
        if (maxTokens == null) limits.remove(key) else limits[key] = maxTokens
    }

    fun get(uid: Int, sessionId: String): Int? =
        if (sessionId.isBlank()) null else limits[SessionKey(uid, sessionId)]
}
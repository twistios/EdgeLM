package ai.edgelm.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionGenerationLimitRegistryTest {

    @Test
    fun `given same session ID from different UIDs when setting limits then values stay isolated`() {
        val registry = SessionGenerationLimitRegistry()
        registry.set(uid = 1001, sessionId = "conversation", maxTokens = 256)
        registry.set(uid = 1002, sessionId = "conversation", maxTokens = 128)

        assertEquals(256, registry.get(uid = 1001, sessionId = "conversation"))
        assertEquals(128, registry.get(uid = 1002, sessionId = "conversation"))
    }

    @Test
    fun `given session override when cleared then only matching UID override is removed`() {
        val registry = SessionGenerationLimitRegistry()
        registry.set(uid = 1001, sessionId = "conversation", maxTokens = 256)
        registry.set(uid = 1002, sessionId = "conversation", maxTokens = 128)

        registry.set(uid = 1001, sessionId = "conversation", maxTokens = null)

        assertNull(registry.get(uid = 1001, sessionId = "conversation"))
        assertEquals(128, registry.get(uid = 1002, sessionId = "conversation"))
    }

    @Test
    fun `given invalid session override when set then existing value is retained`() {
        val registry = SessionGenerationLimitRegistry()
        registry.set(uid = 1001, sessionId = "conversation", maxTokens = 256)

        assertTrue(runCatching {
            registry.set(uid = 1001, sessionId = "conversation", maxTokens = 0)
        }.isFailure)
        assertTrue(runCatching {
            registry.set(uid = 1001, sessionId = "", maxTokens = 128)
        }.isFailure)
        assertEquals(256, registry.get(uid = 1001, sessionId = "conversation"))
    }
}
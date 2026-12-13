package ai.edgelm.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerationLimitPolicyTest {

    @Test
    fun `given no stored value when loading then default is 512`() {
        val settings = GenerationLimitSettings(
            readStoredValue = { defaultValue -> defaultValue },
            persistValue = {},
        )

        assertEquals(512, settings.load())
    }

    @Test
    fun `given valid value when saving and reloading then value persists`() {
        var storedValue: Int? = null
        fun settings() = GenerationLimitSettings(
            readStoredValue = { defaultValue -> storedValue ?: defaultValue },
            persistValue = { storedValue = it },
        )

        assertTrue(settings().save(256))
        assertEquals(256, settings().load())
    }

    @Test
    fun `given invalid stored value when loading then default is used`() {
        val settings = GenerationLimitSettings(
            readStoredValue = { 0 },
            persistValue = {},
        )

        assertEquals(GenerationLimitPolicy.DEFAULT_BASE_LIMIT, settings.load())
    }

    @Test
    fun `given nonpositive value when saving then stored value is unchanged`() {
        var storedValue = 128
        val settings = GenerationLimitSettings(
            readStoredValue = { storedValue },
            persistValue = { storedValue = it },
        )

        assertFalse(settings.save(0))
        assertFalse(settings.save(-1))
        assertEquals(128, storedValue)
    }

    @Test
    fun `given input when parsing then only positive whole numbers are accepted`() {
        assertEquals(256, GenerationLimitPolicy.parsePositiveLimit("256"))
        assertNull(GenerationLimitPolicy.parsePositiveLimit(""))
        assertNull(GenerationLimitPolicy.parsePositiveLimit("text"))
        assertNull(GenerationLimitPolicy.parsePositiveLimit("0"))
        assertNull(GenerationLimitPolicy.parsePositiveLimit("-1"))
        assertNull(GenerationLimitPolicy.parsePositiveLimit("2147483648"))
    }

    @Test
    fun `given simple and advanced modes when checking setting visibility then only advanced shows it`() {
        assertFalse(GenerationLimitPolicy.showGenerationLimitSetting(simpleMode = true))
        assertTrue(GenerationLimitPolicy.showGenerationLimitSetting(simpleMode = false))
    }

    @Test
    fun `given runtime and external UIDs when checking update access then only runtime UID is allowed`() {
        assertTrue(GenerationLimitPolicy.canSetBaseLimit(callingUid = 1001, runtimeUid = 1001))
        assertFalse(GenerationLimitPolicy.canSetBaseLimit(callingUid = 1002, runtimeUid = 1001))
    }

    @Test
    fun `given base session turn and context limits when resolving then lowest ceiling applies`() {
        assertEquals(128, GenerationLimitPolicy.resolveLimit(512, 256, 128, 1000))
        assertEquals(256, GenerationLimitPolicy.resolveLimit(512, 256, 512, 1000))
        assertEquals(256, GenerationLimitPolicy.resolveLimit(512, 256, null, 1000))
        assertEquals(100, GenerationLimitPolicy.resolveLimit(512, 256, 128, 100))
        assertEquals(256, GenerationLimitPolicy.resolveLimit(256, 512, null, 1000))
    }

    @Test
    fun `given invalid limit inputs when resolving then they are rejected`() {
        assertTrue(runCatching { GenerationLimitPolicy.resolveLimit(0, null, null, 100) }.isFailure)
        assertTrue(runCatching { GenerationLimitPolicy.resolveLimit(512, 0, null, 100) }.isFailure)
        assertTrue(runCatching { GenerationLimitPolicy.resolveLimit(512, null, -1, 100) }.isFailure)
        assertTrue(runCatching { GenerationLimitPolicy.resolveLimit(512, null, null, -1) }.isFailure)
    }
}
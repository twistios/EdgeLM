package ai.edgelm.runtime

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaygroundStatusTest {
    @Test
    fun `given an installed chat model when none is selected then prompt to select a model`() {
        assertEquals(
            "● Connected · no model selected — choose one in Runtime",
            playgroundStatusText(
                connected = true,
                hasInstalledChatModel = true,
                activeModel = null,
                warmModel = null,
            ),
        )
    }

    @Test
    fun `given no installed chat model when none is selected then prompt to download one`() {
        assertEquals(
            "● Connected · no model installed — download one first",
            playgroundStatusText(
                connected = true,
                hasInstalledChatModel = false,
                activeModel = null,
                warmModel = null,
            ),
        )
    }
}
package ai.edgelm.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaygroundAutoScrollPolicyTest {
    @Test
    fun `given scroll is first required when delay has not elapsed then wait`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(500L), policy.onScrollRequired(1_000L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(1L), policy.onScrollRequired(1_499L))
    }

    @Test
    fun `given delay elapsed when scroll is required then follow immediately`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(1_000L)

        assertEquals(PlaygroundAutoScrollPolicy.Decision.Follow, policy.onScrollRequired(1_500L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Follow, policy.onScrollRequired(1_501L))
    }

    @Test
    fun `given follow is waiting when more tokens arrive then do not restart delay`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(100L)

        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(300L), policy.onScrollRequired(300L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(1L), policy.onScrollRequired(599L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Follow, policy.onScrollRequired(600L))
    }

    @Test
    fun `given output starts before scrolling is required when content later overflows then keep original delay`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(500L), policy.onOutputChanged(1_000L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(400L), policy.onOutputChanged(1_100L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(300L), policy.onScrollRequired(1_200L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Follow, policy.onScrollRequired(1_500L))
    }

    @Test
    fun `given follow is pending or active when user scrolls up then disable immediately`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(100L)

        policy.stopFollowing()

        assertFalse(policy.isFollowing)
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Disabled, policy.onScrollRequired(700L))
    }

    @Test
    fun `given output delay is pending when user scrolls up then disable immediately`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onOutputChanged(100L)

        policy.stopFollowing()

        assertEquals(PlaygroundAutoScrollPolicy.Decision.Disabled, policy.onOutputChanged(200L))
    }

    @Test
    fun `given follow was stopped when user returns to bottom then start a new delay`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(100L)
        policy.stopFollowing()
        policy.resumeFollowing()

        assertTrue(policy.isFollowing)
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Wait(500L), policy.onScrollRequired(700L))
        assertEquals(PlaygroundAutoScrollPolicy.Decision.Follow, policy.onScrollRequired(1_200L))
    }

    @Test
    fun `given layout reaches end without a direct user drag then do not resume`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertFalse(
            policy.shouldResumeAfterScroll(
                currentScrollY = 620,
                maxScrollY = 600,
                bottomTolerance = 8,
                directUserDrag = false,
            ),
        )
    }

    @Test
    fun `given user scrolls toward bottom when near the end then resume`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertTrue(
            policy.shouldResumeAfterScroll(
                currentScrollY = 592,
                maxScrollY = 600,
                bottomTolerance = 8,
                directUserDrag = true,
            ),
        )
    }

    @Test
    fun `given user deliberately drags toward the end while scroll position is unchanged then resume`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertTrue(
            policy.shouldResumeAfterScroll(
                currentScrollY = 592,
                maxScrollY = 600,
                bottomTolerance = 8,
                directUserDrag = true,
            ),
        )
    }

    @Test
    fun `given fling continues after release toward bottom when near the end then do not resume`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertFalse(
            policy.shouldResumeAfterScroll(
                currentScrollY = 592,
                maxScrollY = 600,
                bottomTolerance = 8,
                directUserDrag = false,
            ),
        )
    }

    @Test
    fun `given last bubble grows while finger stays still when checking return gesture then do not detect a drag`() {
        val policy = PlaygroundAutoScrollPolicy()
        val directUserDrag = policy.hasDraggedTowardEnd(
            touchStartY = 200f,
            currentTouchY = 200f,
            minimumMovementPx = 8f,
        )

        assertFalse(
            policy.shouldResumeAfterScroll(
                currentScrollY = 592,
                maxScrollY = 600,
                bottomTolerance = 8,
                directUserDrag = directUserDrag,
            ),
        )
    }

    @Test
    fun `given finger moves toward chat end when beyond touch slop then detect a drag`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertTrue(
            policy.hasDraggedTowardEnd(
                touchStartY = 200f,
                currentTouchY = 180f,
                minimumMovementPx = 8f,
            ),
        )
    }

    @Test
    fun `given finger moves down beyond touch slop when checking away gesture then detect a drag`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertTrue(
            policy.hasDraggedAwayFromEnd(
                touchStartY = 200f,
                currentTouchY = 220f,
                minimumMovementPx = 8f,
            ),
        )
    }

    @Test
    fun `given fling moves toward older messages when checking direction then stop following`() {
        val policy = PlaygroundAutoScrollPolicy()

        assertTrue(policy.flingMovesAwayFromEnd(scrollVelocityY = -1))
        assertFalse(policy.flingMovesAwayFromEnd(scrollVelocityY = 0))
        assertFalse(policy.flingMovesAwayFromEnd(scrollVelocityY = 1))
    }

    @Test
    fun `given follow delay elapsed when layout end shrinks then correct to the current end`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(1_000L)
        policy.onScrollRequired(1_500L)

        assertTrue(
            policy.shouldAdjustAfterLayoutShrink(
                targetScrollY = 500,
                currentScrollY = 600,
            ),
        )
    }

    @Test
    fun `given follow delay has not elapsed when layout end shrinks then do not adjust yet`() {
        val policy = PlaygroundAutoScrollPolicy()
        policy.onScrollRequired(1_000L)

        assertFalse(
            policy.shouldAdjustAfterLayoutShrink(
                targetScrollY = 500,
                currentScrollY = 600,
            ),
        )
    }
}
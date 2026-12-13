package ai.edgelm.runtime

internal class PlaygroundAutoScrollPolicy(
    private val startupDelayMillis: Long = 500L,
) {
    sealed interface Decision {
        data object Disabled : Decision
        data object Follow : Decision
        data class Wait(val remainingMillis: Long) : Decision
    }

    private var following = true
    private var followReleased = false
    private var followDelayStartedAtMillis: Long? = null

    init {
        require(startupDelayMillis >= 0L)
    }

    val isFollowing: Boolean
        get() = following

    fun hasDraggedAwayFromEnd(
        touchStartY: Float,
        currentTouchY: Float,
        minimumMovementPx: Float,
    ): Boolean = currentTouchY > touchStartY + minimumMovementPx

    fun hasDraggedTowardEnd(
        touchStartY: Float,
        currentTouchY: Float,
        minimumMovementPx: Float,
    ): Boolean = currentTouchY < touchStartY - minimumMovementPx

    fun flingMovesAwayFromEnd(scrollVelocityY: Int): Boolean = scrollVelocityY < 0

    fun shouldAdjustAfterLayoutShrink(targetScrollY: Int, currentScrollY: Int): Boolean =
        following && followReleased && targetScrollY < currentScrollY

    fun shouldResumeAfterScroll(
        currentScrollY: Int,
        maxScrollY: Int,
        bottomTolerance: Int,
        directUserDrag: Boolean,
    ): Boolean = directUserDrag && currentScrollY >= maxScrollY - bottomTolerance

    fun onOutputChanged(nowMillis: Long): Decision = onScrollRequired(nowMillis)

    fun onScrollRequired(nowMillis: Long): Decision {
        if (!following) return Decision.Disabled
        if (followReleased) return Decision.Follow

        val startedAt = followDelayStartedAtMillis ?: nowMillis.also {
            followDelayStartedAtMillis = it
        }
        val elapsedMillis = nowMillis - startedAt
        if (elapsedMillis >= startupDelayMillis) {
            followReleased = true
            return Decision.Follow
        }
        return Decision.Wait(startupDelayMillis - elapsedMillis)
    }

    fun stopFollowing() {
        following = false
        followReleased = false
        followDelayStartedAtMillis = null
    }

    fun resumeFollowing() {
        following = true
        followReleased = false
        followDelayStartedAtMillis = null
    }
}
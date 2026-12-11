package com.rohan.answerai

/**
 * Services ke beech chhota sa shared store.
 * Accessibility service jo text padhta hai, bubble wahi text uthata hai.
 */
object BubbleStore {
    @Volatile var lastScreenText: String? = null
    @Volatile var lastSelectedText: String? = null
}

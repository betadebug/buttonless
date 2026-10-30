package com.buttonless.app.haptics

/**
 * Abstraction for triggering tactile haptic feedback.
 * Adheres to Dependency Inversion (DIP) and Single Responsibility (SRP).
 */
interface HapticsManager {
    /**
     * Light click feedback for primary taps (e.g. tile tap, widget tap, button press).
     */
    fun performClick()

    /**
     * Subtle tick feedback when stepping sliders or continuous adjustments.
     */
    fun performTick()

    /**
     * Firm feedback when hitting min or max volume boundaries.
     */
    fun performLimit()
}

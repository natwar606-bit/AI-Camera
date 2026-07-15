package com.imagecapture.core.model

/**
 * Domain representation of the physical camera lens that is currently selected.
 *
 * This enum is intentionally free of any Android framework types so that it can be
 * shared across pure-Kotlin, presentation, and infrastructure modules.
 */
enum class LensFacing {
    /** The rear (world-facing) camera. */
    BACK,

    /** The front (selfie) camera. */
    FRONT;

    /** Returns the opposite lens, used when toggling between front and back cameras. */
    fun toggled(): LensFacing = if (this == BACK) FRONT else BACK
}

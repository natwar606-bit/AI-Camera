package com.imagecapture.core.model

/**
 * Domain classification of recoverable camera failures.
 *
 * These values are surfaced to the presentation layer so the UI can render an
 * appropriate, user-friendly message without depending on Android exception types.
 */
enum class CameraError {
    /** The camera is currently held by another application. */
    CAMERA_IN_USE,

    /** The camera hardware was disconnected or became unavailable. */
    HARDWARE_UNAVAILABLE,

    /** The capture could not be written because storage is full or inaccessible. */
    STORAGE_ERROR,

    /** Binding the camera use cases to the lifecycle failed. */
    BINDING_FAILED,

    /** An unexpected error occurred that does not fit the other categories. */
    UNKNOWN,
}

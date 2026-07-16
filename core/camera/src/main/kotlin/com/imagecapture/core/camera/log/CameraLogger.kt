package com.imagecapture.core.camera.log

import android.util.Log

/**
 * Small structured logging facade for the camera pipeline.
 *
 * Centralizing logging behind a single object keeps tag usage consistent, makes it
 * trivial to route logs elsewhere (e.g. Crashlytics) in later phases, and avoids
 * scattering [Log] calls throughout the codebase.
 *
 * All methods are thread-safe: they delegate directly to the thread-safe [Log] API.
 */
object CameraLogger {

    private const val TAG = "ImageCapture"

    /** Logs a debug-level [message] for the given [component]. */
    fun d(component: String, message: String) {
        Log.d(TAG, format(component, message))
    }

    /** Logs an info-level [message] for the given [component]. */
    fun i(component: String, message: String) {
        Log.i(TAG, format(component, message))
    }

    /** Logs a warning-level [message] for the given [component]. */
    fun w(component: String, message: String, throwable: Throwable? = null) {
        Log.w(TAG, format(component, message), throwable)
    }

    /** Logs an error-level [message] and optional [throwable] for the given [component]. */
    fun e(component: String, message: String, throwable: Throwable? = null) {
        Log.e(TAG, format(component, message), throwable)
    }

    private fun format(component: String, message: String): String = "[$component] $message"
}

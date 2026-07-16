package com.imagecapture.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point.
 *
 * [HiltAndroidApp] triggers Hilt's code generation and creates the application-scoped
 * dependency graph that every other component draws from.
 */
@HiltAndroidApp
class ImageCaptureApplication : Application()

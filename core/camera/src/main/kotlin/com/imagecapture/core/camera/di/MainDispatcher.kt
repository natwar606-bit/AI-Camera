package com.imagecapture.core.camera.di

import javax.inject.Qualifier

/** Qualifier for the main (UI) [kotlinx.coroutines.CoroutineDispatcher]. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher

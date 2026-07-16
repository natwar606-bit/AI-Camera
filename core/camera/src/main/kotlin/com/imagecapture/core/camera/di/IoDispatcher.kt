package com.imagecapture.core.camera.di

import javax.inject.Qualifier

/** Qualifier for the IO [kotlinx.coroutines.CoroutineDispatcher] used for disk work. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

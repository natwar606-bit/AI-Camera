package com.imagecapture.core.camera.di

import com.imagecapture.core.camera.CameraController
import com.imagecapture.core.camera.internal.DefaultCameraController
import com.imagecapture.core.camera.storage.ImageStorage
import com.imagecapture.core.camera.storage.MediaStoreImageStorage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

/**
 * Hilt bindings for the camera infrastructure.
 *
 * Binds the CameraX-backed implementations to their domain interfaces so that consumers
 * depend only on [CameraController] and [ImageStorage].
 */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class CameraModule {

    @Binds
    @Singleton
    abstract fun bindCameraController(impl: DefaultCameraController): CameraController

    @Binds
    @Singleton
    abstract fun bindImageStorage(impl: MediaStoreImageStorage): ImageStorage

    companion object {
        @Provides
        @MainDispatcher
        fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

        @Provides
        @IoDispatcher
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    }
}

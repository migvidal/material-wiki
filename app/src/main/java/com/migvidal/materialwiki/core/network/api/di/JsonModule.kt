package com.migvidal.materialwiki.core.network.api.di

import com.migvidal.materialwiki.feature.page.image_details.MagnusToolsImageDetailsModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object JsonModule {
    @Provides
    @Singleton
    fun providesJson() = Json { ignoreUnknownKeys = true }
}
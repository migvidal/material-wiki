package com.migvidal.materialwiki.core.network.api.di

import com.migvidal.materialwiki.BuildConfig
import com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons.FakeOfflineWikiCommonsApi
import com.migvidal.materialwiki.core.network.api.api_service.wikimedia_commons.NetworkWikiCommonsApi
import com.migvidal.materialwiki.core.network.api.api_service.wikipedia.FakeOfflineWikipediaApi
import com.migvidal.materialwiki.core.network.api.api_service.wikipedia.NetworkWikipediaApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent


@Suppress("KotlinConstantConditions", "SimplifyBooleanWithConstants")
const val IS_MOCKED = BuildConfig.FLAVOR == "mocked"

@Module
@InstallIn(SingletonComponent::class)
object WikipediaApiModule {
    @Provides
    fun providesApiService(fakeApi: FakeOfflineWikipediaApi, networkApi: NetworkWikipediaApi) =
        if (IS_MOCKED) fakeApi else networkApi
}

@Module
@InstallIn(SingletonComponent::class)
object WikiCommonsApiModule {
    @Provides
    fun providesApiService(fakeApi: FakeOfflineWikiCommonsApi, networkApi: NetworkWikiCommonsApi) =
        if (IS_MOCKED) fakeApi else networkApi
}
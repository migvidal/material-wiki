package com.migvidal.materialwiki.core.data.network.api.di

import com.migvidal.materialwiki.BuildConfig
import com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons.FakeMagnusToolsWikiCommonsApi
import com.migvidal.materialwiki.core.data.network.api.api_service.magnus_tools_wiki_commons.NetworkMagnusToolsWikiCommonsApi
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.FakeWikipediaApi
import com.migvidal.materialwiki.core.data.network.api.api_service.wikipedia.NetworkWikipediaApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Suppress("KotlinConstantConditions", "SimplifyBooleanWithConstants")
const val IS_MOCKED = BuildConfig.FLAVOR == "mocked"

@Module
@InstallIn(SingletonComponent::class)
object WikipediaApiModule {
    @Provides
    @Singleton
    fun providesApiService(fakeApi: FakeWikipediaApi, networkApi: NetworkWikipediaApi) =
        if (IS_MOCKED) fakeApi else networkApi
}

@Module
@InstallIn(SingletonComponent::class)
object MagnusToolsWikiCommonsApiModule {
    @Provides
    @Singleton
    fun providesApiService(fakeApi: FakeMagnusToolsWikiCommonsApi, networkApi: NetworkMagnusToolsWikiCommonsApi) =
        if (IS_MOCKED) fakeApi else networkApi
}
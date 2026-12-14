package com.migvidal.materialwiki.core.data.storage.db.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.migvidal.materialwiki.core.data.storage.db.DbCallbacks
import com.migvidal.materialwiki.core.data.storage.db.MaterialWikiDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    internal fun provideDatabase(@ApplicationContext context: Context) =
        Room.databaseBuilder<MaterialWikiDatabase>(context = context, name = "material_wiki")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    @Singleton
    fun provideTextDao(db: MaterialWikiDatabase) = db.textDao()

    @Provides
    @Singleton
    fun provideTitleDao(db: MaterialWikiDatabase) = db.titleDao()

    @Provides
    @Singleton
    fun provideImageDao(db: MaterialWikiDatabase) = db.imageDao()

    @Provides
    @Singleton
    fun provideDayImageDao(db: MaterialWikiDatabase) = db.dayImageDao()

    @Provides
    @Singleton
    fun provideFeedArticleDao(db: MaterialWikiDatabase) = db.feedArticleDao()

    @Provides
    @Singleton
    fun provideOnThisDayInfoDao(db: MaterialWikiDatabase) = db.onThisDayInfoDao()

    @Provides
    @Singleton
    fun provideMostReadInfoDao(db: MaterialWikiDatabase) = db.mostReadInfoDao()

    @Provides
    @Singleton
    fun provideExtendedArticleDao(db: MaterialWikiDatabase) = db.extendedArticleDao()

    @Provides
    @Singleton
    fun provideImageFileDao(db: MaterialWikiDatabase) = db.imageFileDao()

    @Provides
    @Singleton
    fun provideImageDescriptionDao(db: MaterialWikiDatabase) = db.imageDescriptionDao()

    @Provides
    @Singleton
    fun provideImageLicenseDao(db: MaterialWikiDatabase) = db.imageLicenseDao()

    @Provides
    @Singleton
    fun provideImageVersionDao(db: MaterialWikiDatabase) = db.imageVersionDao()

    @Provides
    @Singleton
    fun provideDbCallbacks(db: MaterialWikiDatabase) = DbCallbacks(db)
}
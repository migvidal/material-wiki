package com.migvidal.materialwiki.core.data.storage.db

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.migvidal.materialwiki.core.data.storage.db.daos.DayImageDao
import com.migvidal.materialwiki.core.data.storage.db.daos.ExtendedArticleDao
import com.migvidal.materialwiki.core.data.storage.db.daos.FeedArticleDao
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageDao
import com.migvidal.materialwiki.core.data.storage.db.daos.ImageFileDao
import com.migvidal.materialwiki.core.data.storage.db.daos.MostReadInfoDao
import com.migvidal.materialwiki.core.data.storage.db.daos.OnThisDayInfoDao
import com.migvidal.materialwiki.core.data.storage.db.daos.TextDao
import com.migvidal.materialwiki.core.data.storage.db.daos.TitleDao
import javax.inject.Singleton

@Database(
    version = 1,
    entities = [
        ImageEntity::class,
        TextEntity::class,
        TitleEntity::class,
        FeedArticleEntity::class,
        FeedArticleEntity.OnThisDayInfoEntity::class,
        FeedArticleEntity.MostReadInfoEntity::class,
        DayImageEntity::class,
        ExtendedArticleEntity::class,
        ImageFileEntity::class,
        ImageFileEntity.ImageVersionEntity::class,
        ImageFileEntity.ImageLicenseEntity::class,
        ImageFileEntity.ImageDescriptionEntity::class,
    ],
    //exportSchema = true,
)
@ColumnTypeConverters(Converters::class)
abstract class MaterialWikiDatabase : RoomDatabase() {
    abstract fun feedArticleDao(): FeedArticleDao
    abstract fun mostReadInfoDao(): MostReadInfoDao
    abstract fun onThisDayInfoDao(): OnThisDayInfoDao
    abstract fun dayImageDao(): DayImageDao
    abstract fun imageDao(): ImageDao
    abstract fun textDao(): TextDao
    abstract fun titleDao(): TitleDao
    abstract fun extendedArticleDao(): ExtendedArticleDao
    abstract fun imageFileDao(): ImageFileDao
    abstract fun imageDescriptionDao(): ImageFileDao.ImageDescriptionDao
    abstract fun imageLicenseDao(): ImageFileDao.ImageLicenseDao
    abstract fun imageVersionDao(): ImageFileDao.ImageVersionDao
}

@Singleton
class DbCallbacks(private val roomDatabase: RoomDatabase) {
    suspend fun clearTables() = roomDatabase.clearAllTables()
}
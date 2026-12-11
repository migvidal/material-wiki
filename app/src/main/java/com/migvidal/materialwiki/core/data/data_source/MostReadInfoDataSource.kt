package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.MostReadInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.OnThisDayInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.MostReadInfoDao
import com.migvidal.materialwiki.core.data.storage.db.daos.OnThisDayInfoDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MostReadInfoDataSource @Inject constructor(private val mostReadInfoDao: MostReadInfoDao) {
    suspend fun cacheMostReadInfo(vararg entity: MostReadInfoEntity): List<MostReadInfoEntity> {
        mostReadInfoDao.insert(*entity)
        return entity.toList()
    }
}
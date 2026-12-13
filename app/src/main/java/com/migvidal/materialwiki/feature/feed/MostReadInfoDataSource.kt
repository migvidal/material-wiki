package com.migvidal.materialwiki.feature.feed

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.MostReadInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.MostReadInfoDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MostReadInfoDataSource @Inject constructor(private val mostReadInfoDao: MostReadInfoDao) {
    suspend fun cacheMostReadInfo(vararg entity: MostReadInfoEntity): List<MostReadInfoEntity> {
        mostReadInfoDao.insert(*entity)
        return entity.toList()
    }
}
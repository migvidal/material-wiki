package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity
import com.migvidal.materialwiki.core.data.storage.db.FeedArticleEntity.OnThisDayInfoEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.OnThisDayInfoDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OnThisDayInfoDataSource @Inject constructor(private val onThisDayInfoDao: OnThisDayInfoDao) {
    suspend fun cacheOnThisDayInfo(vararg entity: OnThisDayInfoEntity): List<OnThisDayInfoEntity> {
        onThisDayInfoDao.insert(*entity)
        return entity.toList()
    }
}
package com.migvidal.materialwiki.core.data.data_source

import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import com.migvidal.materialwiki.core.data.storage.db.TitleEntity
import com.migvidal.materialwiki.core.data.storage.db.daos.TextDao
import com.migvidal.materialwiki.core.data.storage.db.daos.TitleDao
import com.migvidal.materialwiki.feature.feed.model.ApiFeed
import com.migvidal.materialwiki.feature.feed.model.Titles
import com.migvidal.materialwiki.feature.feed.model.toDbEntity
import kotlinx.datetime.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.toTypedArray
import kotlin.uuid.Uuid

@Singleton
class TextDataSource @Inject constructor(
    private val textDao: TextDao,
    private val titleDao: TitleDao,
) {
    fun getTextsFlow(id: Uuid) = textDao.getById(id)
    fun getTitlesFlow(id: Uuid) = titleDao.getById(id)

    suspend fun cacheTexts(vararg textWrapper: ApiFeed.ImageOfTheDay.TextWrapper): List<TextEntity> {
        val entities = textWrapper.map { it.toDbEntity() }
        textDao.insert(*entities.toTypedArray())
        return entities
    }

    suspend fun cacheTitles(vararg apiTitles: Titles): List<TitleEntity> {
        val entities = apiTitles.map { it.toDbEntity() }
        titleDao.insert(*entities.toTypedArray())
        return entities
    }
}
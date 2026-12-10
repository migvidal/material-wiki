package com.migvidal.materialwiki.core.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.migvidal.materialwiki.core.storage.db.TextEntity
import com.migvidal.materialwiki.core.storage.db.TitleEntity
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface TitleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg titleEntity: TitleEntity): LongArray

    @Query("DELETE FROM title")
    suspend fun deleteAll()

    @Query("SELECT * FROM title WHERE id = :id")
    fun getById(id: Uuid): Flow<TitleEntity?>
}
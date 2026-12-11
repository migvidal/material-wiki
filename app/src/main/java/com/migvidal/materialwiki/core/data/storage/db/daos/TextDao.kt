package com.migvidal.materialwiki.core.data.storage.db.daos

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.migvidal.materialwiki.core.data.storage.db.TextEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Dao
interface TextDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg textEntity: TextEntity): LongArray

    @Query("DELETE FROM text")
    suspend fun deleteAll()

    @Query("SELECT * FROM text  WHERE id = :id")
    fun getById(id: Uuid): Flow<TextEntity?>
}
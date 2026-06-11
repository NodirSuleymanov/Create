package com.testchecker.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.testchecker.data.model.ResultEntity

@Dao
interface ResultDao {
    @Insert
    suspend fun insert(result: ResultEntity): Long

    @Query("SELECT * FROM results ORDER BY date DESC")
    fun getAllResults(): LiveData<List<ResultEntity>>

    @Query("SELECT * FROM results ORDER BY date DESC")
    suspend fun getAllResultsOnce(): List<ResultEntity>

    @Delete
    suspend fun delete(result: ResultEntity)

    @Query("DELETE FROM results")
    suspend fun deleteAll()
}

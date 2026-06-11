package com.testchecker.data.db

import android.content.Context
import com.testchecker.data.model.ResultEntity

class ResultRepository(context: Context) {
    private val dao = AppDatabase.getInstance(context).resultDao()

    val allResults = dao.getAllResults()

    suspend fun insert(result: ResultEntity) = dao.insert(result)
    suspend fun delete(result: ResultEntity) = dao.delete(result)
    suspend fun deleteAll() = dao.deleteAll()
    suspend fun getAllOnce() = dao.getAllResultsOnce()
}

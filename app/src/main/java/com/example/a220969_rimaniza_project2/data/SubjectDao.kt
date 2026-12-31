package com.example.a220969_rimaniza_project2.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY id")
    fun observe(): Flow<List<SubjectEntity>>
    @Insert suspend fun insert(value: SubjectEntity)
    @Update suspend fun update(value: SubjectEntity)
    @Delete suspend fun delete(value: SubjectEntity)
}

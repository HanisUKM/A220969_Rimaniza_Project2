package com.example.a220969_rimaniza_project2.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface ClassScheduleDao {
    @Query("SELECT * FROM class_schedule ORDER BY id")
    fun observe(): Flow<List<ClassScheduleEntity>>
    @Insert suspend fun insert(value: ClassScheduleEntity)
    @Update suspend fun update(value: ClassScheduleEntity)
    @Delete suspend fun delete(value: ClassScheduleEntity)
}

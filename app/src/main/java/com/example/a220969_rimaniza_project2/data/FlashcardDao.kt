package com.example.a220969_rimaniza_project2.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface FlashcardDao {
 @Query("SELECT * FROM flashcards ORDER BY id") fun observe(): Flow<List<FlashcardEntity>>
 @Insert suspend fun insert(card:FlashcardEntity)
 @Update suspend fun update(card:FlashcardEntity)
 @Delete suspend fun delete(card:FlashcardEntity)
}

package com.example.a220969_rimaniza_project2.data
import androidx.room.*
@Entity(tableName="flashcards", foreignKeys=[ForeignKey(entity=SubjectEntity::class,parentColumns=["id"],childColumns=["subjectId"],onDelete=ForeignKey.CASCADE)],indices=[Index("subjectId")])
data class FlashcardEntity(@PrimaryKey(autoGenerate=true) val id:Int=0,val subjectId:Int,val question:String,val answer:String)

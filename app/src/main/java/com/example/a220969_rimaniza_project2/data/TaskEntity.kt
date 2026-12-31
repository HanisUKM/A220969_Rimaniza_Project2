
package com.example.a220969_rimaniza_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    val taskName: String,
    val taskDescription: String,
    val dueDate: String = "",
    val dueTime: String = "",
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isCompleted: Boolean = false
)

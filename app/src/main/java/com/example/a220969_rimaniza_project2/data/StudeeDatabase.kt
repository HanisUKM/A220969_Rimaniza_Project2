package com.example.a220969_rimaniza_project2.data
import android.content.Context
import androidx.room.*
@Database(entities = [
    TaskEntity::class,
    SubjectEntity::class,
    StudyNoteEntity::class,
    ClassScheduleEntity::class,
    ProfileEntity::class,
    SettingsEntity::class, FlashcardEntity::class], version = 2,
    exportSchema = false)
abstract class StudeeDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao
    abstract fun noteDao(): StudyNoteDao
    abstract fun classDao(): ClassScheduleDao
    abstract fun profileDao(): ProfileDao
    abstract fun settingsDao(): SettingsDao
    abstract fun flashcardDao(): FlashcardDao
    companion object {
        private val instances = mutableMapOf<String, StudeeDatabase>()
        @Synchronized fun getDatabase(context: Context): StudeeDatabase {
            val uid = requireNotNull(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid)
            return instances.getOrPut(uid) {
                Room.databaseBuilder(context.applicationContext, StudeeDatabase::class.java, "studee_" + uid)
                    .addMigrations(object : androidx.room.migration.Migration(1, 2) {
                        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE IF NOT EXISTS flashcards (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, subjectId INTEGER NOT NULL, question TEXT NOT NULL, answer TEXT NOT NULL, FOREIGN KEY(subjectId) REFERENCES subjects(id) ON DELETE CASCADE)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS index_flashcards_subjectId ON flashcards(subjectId)")
                            db.execSQL("ALTER TABLE study_notes ADD COLUMN imagePath TEXT")
                        }
                    }).build()
            }
        }
    }
}

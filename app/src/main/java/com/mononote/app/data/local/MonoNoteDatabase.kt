package com.mononote.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mononote.app.data.local.converters.Converters
import com.mononote.app.data.local.dao.NoteDao
import com.mononote.app.data.local.dao.TaskDao
import com.mononote.app.data.model.NoteItem
import com.mononote.app.data.model.TaskItem

@Database(
    entities = [TaskItem::class, NoteItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MonoNoteDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: MonoNoteDatabase? = null

        fun getDatabase(context: Context): MonoNoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MonoNoteDatabase::class.java,
                    "mononote_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

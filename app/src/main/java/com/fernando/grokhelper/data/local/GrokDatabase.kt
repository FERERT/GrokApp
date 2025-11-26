package com.fernando.grokhelper.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fernando.grokhelper.GrokApp
import com.fernando.grokhelper.model.ChatMessage

@Database(
    entities = [ChatMessage::class],
    version = 1,
    exportSchema = false
)
abstract class GrokDatabase : RoomDatabase() {

    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: GrokDatabase? = null

        fun getInstance(): GrokDatabase {
            return INSTANCE ?: synchronized(this) {
                val context = GrokApp.getContext()
                val instance = Room.databaseBuilder(
                    context,
                    GrokDatabase::class.java,
                    "grok_helper_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

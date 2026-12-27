package com.fernando.grokhelper.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fernando.grokhelper.GrokApp
import com.fernando.grokhelper.model.ChatMessage
import com.fernando.grokhelper.model.Conversation

@Database(
    entities = [ChatMessage::class,
                Conversation::class],
    version = 2,
    exportSchema = false
)
abstract class GrokDatabase : RoomDatabase() {

    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun conversationDao(): ConversationDao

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
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

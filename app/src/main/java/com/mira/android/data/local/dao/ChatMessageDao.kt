package com.mira.android.data.local.dao
import androidx.room.*
import com.mira.android.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow
@Dao interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY createdAt, id") fun observeAll(): Flow<List<ChatMessageEntity>>
    @Insert suspend fun insert(message: ChatMessageEntity): Long
    @Query("DELETE FROM chat_messages") suspend fun clear()
    @Query("SELECT * FROM chat_messages") suspend fun allOnce(): List<ChatMessageEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restore(items: List<ChatMessageEntity>)
}

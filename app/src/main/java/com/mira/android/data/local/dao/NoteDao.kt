package com.mira.android.data.local.dao
import androidx.room.*
import com.mira.android.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow
@Dao interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC") fun observeAll(): Flow<List<NoteEntity>>
    @Query("SELECT * FROM notes WHERE id = :id") suspend fun get(id: Long): NoteEntity?
    @Insert suspend fun insert(note: NoteEntity): Long
    @Update suspend fun update(note: NoteEntity)
    @Query("DELETE FROM notes WHERE id = :id") suspend fun delete(id: Long)
    @Query("UPDATE notes SET pinned = :pinned, updatedAt = :updatedAt WHERE id = :id") suspend fun setPinned(id: Long, pinned: Boolean, updatedAt: Long)
    @Query("SELECT * FROM notes") suspend fun allOnce(): List<NoteEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun restore(items: List<NoteEntity>)
    @Query("DELETE FROM notes") suspend fun clear()
}

package com.mira.android.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.*

data class NoteListState(val notes: List<Note> = emptyList())

class NoteListViewModel(private val repository: NoteRepository) : ViewModel() {
    val state: StateFlow<NoteListState> = repository.observeNotes()
        .map(::NoteListState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoteListState())
    suspend fun confirmRemember(draft: NoteDraft) { repository.create(draft) }
    fun cancelRemember() = Unit
    suspend fun delete(id: Long) = repository.delete(id)
    suspend fun setPinned(id: Long, pinned: Boolean) = repository.setPinned(id, pinned)
}

package com.mira.android.feature.notes

import androidx.lifecycle.ViewModel
import com.mira.android.domain.model.NoteDraft
import com.mira.android.domain.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class NoteEditorViewModel(private val repository: NoteRepository) : ViewModel() {
    private val _content = MutableStateFlow("")
    val content = _content.asStateFlow()
    fun edit(value: String) { _content.value = value }
    suspend fun save(): Long = repository.create(NoteDraft(_content.value.trim()))
}

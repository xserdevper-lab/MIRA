package com.mira.android.feature.knowledge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mira.android.domain.model.KnowledgeDocument
import com.mira.android.domain.repository.KnowledgeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class KnowledgeState(val documents:List<KnowledgeDocument> = emptyList())
class KnowledgeViewModel(private val repository:KnowledgeRepository):ViewModel(){val state=repository.observeDocuments().map(::KnowledgeState).stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),KnowledgeState());fun delete(id:Long)=viewModelScope.launch{repository.deleteDocument(id)}}
data class KnowledgeEntryEditorState(val category:String="",val code:String="",val meaning:String="",val program:String="",val table:String="",val location:String="",val notes:String=""){val programDisplay get()=program.ifBlank{"ยังไม่ได้ระบุ"};val tableDisplay get()=table.ifBlank{"ยังไม่ได้ระบุ"}}

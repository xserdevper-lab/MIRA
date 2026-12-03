package com.mira.android.feature.chat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mira.android.domain.model.*
import com.mira.android.domain.repository.ChatHistoryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class ChatState(val messages:List<ChatMessage> = emptyList(),val sending:Boolean=false,val pendingNote:NoteDraft?=null)
class ChatViewModel(private val orchestrator:ChatOrchestrator,history:ChatHistoryRepository):ViewModel(){private val busy=MutableStateFlow(false);private val pending=MutableStateFlow<NoteDraft?>(null);val state:StateFlow<ChatState> = combine(history.observeMessages(),busy,pending){m,b,p->ChatState(m,b,p)}.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),ChatState());fun send(text:String)=viewModelScope.launch{if(text.isBlank())return@launch;busy.value=true;runCatching{orchestrator.handle(text)}.onSuccess{if(it is ChatOutcome.NoteConfirmation)pending.value=it.draft};busy.value=false};fun confirmNote()=viewModelScope.launch{pending.value?.let{orchestrator.confirmNote(it)};pending.value=null};fun cancelNote(){pending.value=null}}

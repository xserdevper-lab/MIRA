package com.mira.android.feature.pdf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class PdfImportState(val loading:Boolean=false,val draft:PdfImportDraft?=null,val error:String?=null)
class PdfImportViewModel(private val coordinator:PdfImportCoordinator):ViewModel(){private val _state=MutableStateFlow(PdfImportState());val state=_state.asStateFlow();fun prepare(uri:Uri)=viewModelScope.launch{_state.value=PdfImportState(true);_state.value=runCatching{PdfImportState(draft=coordinator.prepare(uri))}.getOrElse{PdfImportState(error=it.message)}}}

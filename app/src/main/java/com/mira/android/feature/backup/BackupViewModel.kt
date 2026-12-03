package com.mira.android.feature.backup
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class BackupUiState(val message:String="",val busy:Boolean=false,val preview:BackupPreview?=null)
class BackupViewModel(private val repository:BackupRepository,private val resolver:ContentResolver):ViewModel(){private val _state=MutableStateFlow(BackupUiState());val state=_state.asStateFlow();fun export(uri:Uri)=viewModelScope.launch{_state.value=BackupUiState(busy=true);_state.value=runCatching{resolver.openOutputStream(uri)?.use{repository.export(it)}?:error("สร้างไฟล์ไม่ได้");BackupUiState("สำรองข้อมูลเรียบร้อย")}.getOrElse{BackupUiState("สำรองไม่สำเร็จ: ${it.message}")}};fun preview(uri:Uri)=viewModelScope.launch{_state.value=BackupUiState(busy=true);_state.value=runCatching{val p=resolver.openInputStream(uri)?.use{repository.preview(it)}?:error("เปิดไฟล์ไม่ได้");BackupUiState(preview=p)}.getOrElse{BackupUiState("ตรวจไฟล์ไม่สำเร็จ: ${it.message}")}};fun restore(uri:Uri,mode:RestoreMode)=viewModelScope.launch{_state.value=BackupUiState(busy=true);_state.value=runCatching{resolver.openInputStream(uri)?.use{repository.restore(it,mode)}?:error("เปิดไฟล์ไม่ได้");BackupUiState("กู้คืนข้อมูลเรียบร้อย")}.getOrElse{BackupUiState("กู้คืนไม่สำเร็จ: ${it.message}")}}}

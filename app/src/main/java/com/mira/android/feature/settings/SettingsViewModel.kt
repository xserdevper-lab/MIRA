package com.mira.android.feature.settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
data class SettingsState(val aiEnabled:Boolean=false,val keySaved:Boolean=false)
class SettingsViewModel(private val repository:SettingsRepository):ViewModel(){private val _state=MutableStateFlow(SettingsState(repository.aiEnabled()));val state=_state.asStateFlow();fun setAiEnabled(v:Boolean){repository.setAiEnabled(v);_state.value=_state.value.copy(aiEnabled=v)};fun saveKey(value:String)=viewModelScope.launch{repository.keyStore.save(value.toCharArray());_state.value=_state.value.copy(keySaved=true)}}

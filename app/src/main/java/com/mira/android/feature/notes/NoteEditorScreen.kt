package com.mira.android.feature.notes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@OptIn(ExperimentalMaterial3Api::class) @Composable fun NoteEditorScreen(onBack:()->Unit,onSave:(String,String)->Unit,initialTitle:String="",initialContent:String="") {
 var title by remember{mutableStateOf(initialTitle)}; var content by remember{mutableStateOf(initialContent)}
 Scaffold(topBar={TopAppBar(title={Text("เขียนโน้ต")},navigationIcon={TextButton(onClick=onBack){Text("‹ กลับ")}})}){pad->Column(Modifier.fillMaxSize().padding(pad).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  OutlinedTextField(title,{title=it},Modifier.fillMaxWidth(),label={Text("หัวข้อ (ไม่ใส่ก็ได้)")})
  OutlinedTextField(content,{content=it},Modifier.fillMaxWidth().weight(1f),label={Text("รายละเอียด")},minLines=6)
  Button({onSave(title.ifBlank{content.lineSequence().firstOrNull().orEmpty().take(48)},content.trim())},Modifier.fillMaxWidth(),enabled=content.isNotBlank()){Text("บันทึก")}
 }}
}

package com.mira.android.feature.notes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mira.android.AppContainer
import com.mira.android.domain.model.*
import java.time.Instant
import kotlinx.coroutines.launch
@Composable fun NoteEditorRoute(container:AppContainer,noteId:Long,onBack:()->Unit){var existing by remember{mutableStateOf<Note?>(null)};var loaded by remember{mutableStateOf(noteId==0L)};LaunchedEffect(noteId){if(noteId>0)existing=container.noteRepository.get(noteId);loaded=true};val scope=rememberCoroutineScope();if(loaded)key(existing?.id?:0){NoteEditorScreen(onBack,{draft->scope.launch{val old=existing;if(old==null)container.noteRepository.create(draft)else container.noteRepository.update(old.copy(title=draft.title.ifBlank{draft.content.lineSequence().firstOrNull().orEmpty().take(48)},body=draft.content,pinned=draft.pinned,updatedAt=System.currentTimeMillis(),category=draft.category,tags=draft.tags,status=draft.status,scheduledAt=draft.scheduledAt?.toEpochMilli()));onBack()}},existing)}else Text("กำลังโหลด...")}
@OptIn(ExperimentalMaterial3Api::class) @Composable fun NoteEditorScreen(onBack:()->Unit,onSave:(NoteDraft)->Unit,initial:Note?=null) {
 var title by remember{mutableStateOf(initial?.title.orEmpty())}; var content by remember{mutableStateOf(initial?.body.orEmpty())};var category by remember{mutableStateOf(initial?.category.orEmpty())};var tags by remember{mutableStateOf(initial?.tags.orEmpty())};var status by remember{mutableStateOf(initial?.status.orEmpty())};var dateTime by remember{mutableStateOf(initial?.scheduledAt?.toString().orEmpty())};var pinned by remember{mutableStateOf(initial?.pinned?:false)}
 Scaffold(topBar={TopAppBar(title={Text("เขียนโน้ต")},navigationIcon={TextButton(onClick=onBack){Text("‹ กลับ")}})}){pad->Column(Modifier.fillMaxSize().padding(pad).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  OutlinedTextField(title,{title=it},Modifier.fillMaxWidth(),label={Text("หัวข้อ (ไม่ใส่ก็ได้)")})
  OutlinedTextField(content,{content=it},Modifier.fillMaxWidth().weight(1f),label={Text("รายละเอียด")},minLines=6)
  OutlinedTextField(category,{category=it},Modifier.fillMaxWidth(),label={Text("หมวดหมู่")});OutlinedTextField(tags,{tags=it},Modifier.fillMaxWidth(),label={Text("แท็ก")});OutlinedTextField(status,{status=it},Modifier.fillMaxWidth(),label={Text("สถานะ")});OutlinedTextField(dateTime,{dateTime=it},Modifier.fillMaxWidth(),label={Text("วัน/เวลา (milliseconds, ไม่บังคับ)")});Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){Checkbox(pinned,{pinned=it});Text("ปักหมุด")}
  Button({onSave(NoteDraft(content.trim(),title,pinned,dateTime.toLongOrNull()?.let(Instant::ofEpochMilli),category,tags,status))},Modifier.fillMaxWidth(),enabled=content.isNotBlank()){Text("บันทึก")}
 }}
}

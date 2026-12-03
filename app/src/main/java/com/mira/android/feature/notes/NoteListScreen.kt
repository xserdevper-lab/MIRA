package com.mira.android.feature.notes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mira.android.AppContainer
import com.mira.android.core.design.MiraTokens
import com.mira.android.domain.model.Note
import kotlinx.coroutines.launch
@Composable fun NoteListRoute(container: AppContainer, onBack:()->Unit, onAdd:()->Unit, onEdit:(Long)->Unit) {
 val vm=remember{NoteListViewModel(container.noteRepository)}; val state by vm.state.collectAsState(); val scope=rememberCoroutineScope()
 NoteListScreen(state.notes,onBack,onAdd,onEdit,{id,p->scope.launch{vm.setPinned(id,p)}},{id->scope.launch{vm.delete(id)}})
}
@OptIn(ExperimentalMaterial3Api::class) @Composable fun NoteListScreen(notes:List<Note>,onBack:()->Unit,onAdd:()->Unit,onEdit:(Long)->Unit,onPin:(Long,Boolean)->Unit,onDelete:(Long)->Unit={}) {
 var pending by remember{mutableStateOf<Long?>(null)}
 Scaffold(topBar={TopAppBar(title={Text("โน้ตของฉัน")},navigationIcon={TextButton(onClick=onBack){Text("‹ กลับ")}})},floatingActionButton={FloatingActionButton(onClick=onAdd,containerColor=MiraTokens.Accent){Text("＋",color=MiraTokens.Surface)}}){pad->
  if(notes.isEmpty()) Box(Modifier.fillMaxSize().padding(pad).padding(24.dp)){Text("ยังไม่มีโน้ต\nพิมพ์ “จำไว้ว่า…” ในแชต หรือกด +")}
  else LazyColumn(Modifier.fillMaxSize().background(MiraTokens.SoftSurface).padding(pad),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){items(notes,key={it.id}){n->NoteCard(n,{onPin(n.id,it)},{onEdit(n.id)},{pending=n.id})}}
 }
 pending?.let{id->NoteConfirmationSheet("ลบโน้ตนี้?","ข้อมูลจะถูกลบออกจากมือถือ",{pending=null},{onDelete(id);pending=null})}
}

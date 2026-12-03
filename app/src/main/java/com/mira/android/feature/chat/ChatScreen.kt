package com.mira.android.feature.chat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mira.android.core.design.MiraTokens
import com.mira.android.domain.model.*
@OptIn(ExperimentalMaterial3Api::class) @Composable fun ChatScreen(state:ChatState,onSend:(String)->Unit,onKnowledge:()->Unit,onSettings:()->Unit,onConfirmNote:()->Unit,onCancelNote:()->Unit){var input by remember{mutableStateOf("")};Scaffold(topBar={TopAppBar(title={Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){Text("MIRA",fontWeight=FontWeight.SemiBold)}},navigationIcon={TextButton(onClick=onKnowledge,Modifier.semantics{contentDescription="องค์ความรู้"}){Text("═\n═")}},actions={TextButton(onClick=onSettings,Modifier.semantics{contentDescription="ตั้งค่า"}){Text("⚙")}})},bottomBar={Surface(shadowElevation=10.dp){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){OutlinedTextField(input,{input=it},Modifier.weight(1f).semantics{contentDescription="ข้อความ"},placeholder={Text("ถาม หรือบอกให้ MIRA จำ...")},shape=RoundedCornerShape(28.dp),singleLine=true);Spacer(Modifier.width(8.dp));Button(onClick={val text=input;input="";onSend(text)},enabled=input.isNotBlank()&&!state.sending,shape=RoundedCornerShape(50),colors=ButtonDefaults.buttonColors(containerColor=MiraTokens.Accent),modifier=Modifier.semantics{contentDescription="ส่ง"}){Text("↑")}}}}){pad->LazyColumn(Modifier.fillMaxSize().padding(pad),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){if(state.messages.isEmpty())item{Text("สวัสดีครับ ผมคือ MIRA\nถามชื่อตาราง รหัส ตำแหน่งเครื่อง หรือบอกให้จำโน้ตได้เลย",color=MiraTokens.Muted)};items(state.messages,key={it.id}){m->if(m.role==MessageRole.USER)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){Surface(color=MiraTokens.SoftSurface,shape=RoundedCornerShape(20.dp)){Text(m.text,Modifier.padding(14.dp))}}else KnowledgeResultCard(m.text)}}};state.pendingNote?.let{draft->AlertDialog(onDismissRequest=onCancelNote,title={Text("บันทึกโน้ตนี้ไหม?")},text={Text(draft.content)},dismissButton={TextButton(onClick=onCancelNote){Text("ยกเลิก")}},confirmButton={Button(onClick=onConfirmNote,Modifier.semantics{contentDescription="ยืนยันบันทึกโน้ต"}){Text("บันทึก")}})}}

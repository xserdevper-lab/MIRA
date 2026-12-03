package com.mira.android.feature.notes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mira.android.core.design.MiraTokens
import com.mira.android.domain.model.Note
@Composable fun NoteCard(note: Note, onPin: (Boolean) -> Unit, onEdit: () -> Unit, onDelete: () -> Unit = {}) {
 Card(Modifier.fillMaxWidth(), RoundedCornerShape(25.dp), CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(3.dp)) {
  Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
   Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
    Surface(color=MiraTokens.Accent.copy(alpha=.10f), shape=RoundedCornerShape(50)) { Text("โน้ต", color=MiraTokens.Accent, modifier=Modifier.padding(horizontal=10.dp, vertical=5.dp)) }
    TextButton(onClick={onPin(!note.pinned)}, modifier=Modifier.semantics { contentDescription=if(note.pinned) "เลิกปักหมุด" else "ปักหมุด" }) { Text(if(note.pinned) "● ปักหมุดแล้ว" else "○ ปักหมุด") }
   }
   Text(note.title, style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.SemiBold)
   Text(note.body, style=MaterialTheme.typography.bodyLarge, color=MiraTokens.Muted)
   HorizontalDivider(color=MiraTokens.Hairline)
   Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
    Text(if(note.pinned) "สำคัญ" else "บันทึกในเครื่อง", color=MiraTokens.Muted)
    Row { TextButton(onClick=onDelete) { Text("ลบ", color=MiraTokens.Accent) }; Button(onClick=onEdit, colors=ButtonDefaults.buttonColors(containerColor=MiraTokens.Ink)) { Text("แก้ไข") } }
   }
  }
 }
}

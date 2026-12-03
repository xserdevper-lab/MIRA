package com.mira.android.feature.chat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mira.android.core.design.*
@Composable fun KnowledgeResultCard(text:String){Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=MiraTokens.SoftSurface)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(text);Regex("\\b[a-zA-Z_][a-zA-Z0-9_]{2,}\\b").find(text)?.value?.let{Surface(color=MiraTokens.Accent,shape=RoundedCornerShape(8.dp)){Text(it,Modifier.padding(horizontal=9.dp,vertical=4.dp),color=MiraTokens.Surface,style=MiraCodeStyle)}}}}}

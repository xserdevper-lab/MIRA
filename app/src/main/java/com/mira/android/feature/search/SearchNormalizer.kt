package com.mira.android.feature.search
data class NormalizedQuery(val text:String,val tokens:List<String>)
object SearchNormalizer { fun normalize(input:String):NormalizedQuery { val text=input.trim().lowercase().replace(Regex("\\s+")," ");return NormalizedQuery(text,text.split(' ').filter{it.isNotBlank()}) } }

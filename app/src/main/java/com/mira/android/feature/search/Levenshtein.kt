package com.mira.android.feature.search
object Levenshtein { fun distance(a:String,b:String):Int { var prev=IntArray(b.length+1){it};for(i in a.indices){val cur=IntArray(b.length+1);cur[0]=i+1;for(j in b.indices)cur[j+1]=minOf(cur[j]+1,prev[j+1]+1,prev[j]+if(a[i]==b[j])0 else 1);prev=cur};return prev[b.length] } }

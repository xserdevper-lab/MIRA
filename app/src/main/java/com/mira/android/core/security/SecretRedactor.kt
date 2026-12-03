package com.mira.android.core.security
object SecretRedactor{private val bearer=Regex("(?i)(Authorization\\s*:\\s*Bearer\\s+)[^\\s]+")
 private val key=Regex("(?i)(api[_-]?key\\s*=\\s*)[^\\s]+")
 fun redact(value:String)=value.replace(bearer,"$1[REDACTED]").replace(key,"$1[REDACTED]")}

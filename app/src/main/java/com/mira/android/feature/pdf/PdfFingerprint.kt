package com.mira.android.feature.pdf
import java.io.InputStream
import java.security.MessageDigest
object PdfFingerprint { fun sha256(input:InputStream):String=input.use{stream->val md=MessageDigest.getInstance("SHA-256");val b=ByteArray(8192);while(true){val n=stream.read(b);if(n<0)break;md.update(b,0,n)};md.digest().joinToString(""){"%02x".format(it)}} }

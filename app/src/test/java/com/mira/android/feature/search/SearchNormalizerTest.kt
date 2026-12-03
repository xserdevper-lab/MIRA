package com.mira.android.feature.search
import org.junit.Assert.*
import org.junit.Test
class SearchNormalizerTest { @Test fun normalizes_case_and_spacing_without_damaging_ip(){assertEquals("unitprice",SearchNormalizer.normalize(" UNITPRICE ").text);assertEquals("192.168.1.20",SearchNormalizer.normalize("192.168.1.20").text);assertEquals("เครื่อง ปริ้น",SearchNormalizer.normalize("เครื่อง   ปริ้น").text)} }

package com.mira.android.feature.search
import org.junit.Assert.*
import org.junit.Test
class LevenshteinTest { @Test fun measures_one_character_typo(){assertEquals(1,Levenshtein.distance("unitprice","unitpric"))} }

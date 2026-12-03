package com.mira.android.feature.knowledge
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
class KnowledgeNavigationTest{@get:Rule val rule=createComposeRule();@Test fun menu_contains_approved_destinations(){rule.setContent{KnowledgeDrawer({},{},{},{},{},{},{})};listOf("เพิ่มไฟล์ PDF","เพิ่มโน้ต","เพิ่มข้อมูลด้วยตนเอง","ไฟล์ PDF ที่เพิ่มไว้","โน้ตที่บันทึกไว้","สำรองและกู้คืน").forEach{rule.onNodeWithText(it,substring=true).assertExists()}}}

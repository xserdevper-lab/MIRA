package com.mira.android.feature.pdf
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.mira.android.AppContainer
import com.mira.android.domain.model.*
import kotlinx.coroutines.launch
@Composable fun PdfImportRoute(container:AppContainer,onDone:()->Unit){val coordinator=remember{PdfImportCoordinator(container.applicationContext.contentResolver,PdfBoxTextExtractor())};val vm=remember{PdfImportViewModel(coordinator)};val state by vm.state.collectAsState();val launcher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){it?.let(vm::prepare)};val scope=rememberCoroutineScope();PdfImportScreen(state,{launcher.launch(arrayOf("application/pdf"))},{state.draft?.let{draft->scope.launch{val domain=com.mira.android.domain.model.PdfImportDraft(draft.displayName,draft.fingerprint,draft.chunks.map{KnowledgeChunk(ordinal=it.ordinal,heading=it.heading,displayText=it.displayText,normalizedText=it.normalizedText,pageNumber=it.pageNumber)},draft.importedAt);container.knowledgeRepository.commitImport(domain,DuplicatePolicy.KEEP_BOTH);onDone()}}},onDone)}

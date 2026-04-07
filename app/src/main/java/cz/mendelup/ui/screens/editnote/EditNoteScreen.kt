package cz.mendelup.ui.screens.editnote

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen

@Composable
fun EditNoteScreen(
    navigation: INavigationRouter,
    viewModel: EditNoteViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Navigovat zpět po uložení
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navigation.returnBack()
        }
    }

    BaseScreen(
        topBarText = "Edit Note",
        onBackClick = { navigation.returnBack() },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.saveNote() }
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(8.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Check, contentDescription = "Save Note")
                }
            }
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = state.noteText,
                    onValueChange = { viewModel.onNoteTextChanged(it) },
                    label = { Text("Note text") },
                    placeholder = { Text("Enter your note here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 200.dp),
                    maxLines = Int.MAX_VALUE,
                    singleLine = false
                )
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

package cz.mendelup.ui.screens.addnote

import android.Manifest
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import cz.mendelup.R
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen
import java.io.File

const val TestTagAddNoteTextField = "TestTagAddNoteTextField"
const val TestTagAddNoteSaveButton = "TestTagAddNoteSaveButton"
const val TestTagAddNoteScanButton = "TestTagAddNoteScanButton"
const val TestTagAddNoteImageDialog = "TestTagAddNoteImageDialog"

@Composable
fun AddNoteScreen(
    navigation: INavigationRouter,
    viewModel: AddNoteViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // URI pro dočasnou fotku
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    
    // Launcher pro focení
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            viewModel.onImageCaptured(tempImageUri!!)
            processImageWithOCR(context, tempImageUri!!, viewModel)
        }
    }
    
    // Launcher pro výběr z galerie
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onImageCaptured(uri)
            processImageWithOCR(context, uri, viewModel)
        }
    }
    
    // Launcher pro povolení kamery
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            tempImageUri = createTempImageUri(context)
            tempImageUri?.let { cameraLauncher.launch(it) }
        } else {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    // Navigovat zpět po uložení
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navigation.returnBack()
        }
    }
    
    // Dialog pro výběr zdroje obrázku
    if (state.showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideImageSourceDialog() },
            title = { Text("Scan note from image") },
            text = { Text("Choose image source") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.hideImageSourceDialog()
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Camera")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.hideImageSourceDialog()
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Gallery")
                }
            }
        )
    }

    BaseScreen(
        topBarText = "Add Note",
        onBackClick = { navigation.returnBack() },
        floatingActionButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // FAB pro focení/galerii
                FloatingActionButton(
                    onClick = { viewModel.showImageSourceDialog() },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    if (state.isProcessingImage) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(8.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = "Take Photo"
                        )
                    }
                }
                
                // FAB pro uložení
                FloatingActionButton(
                    onClick = { viewModel.saveNote() },
                    modifier = Modifier.testTag(TestTagAddNoteSaveButton)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Save Note")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Zobrazení vyfocené fotky
            state.capturedImageUri?.let { uri ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Captured image",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    
                    // Loading indikátor při zpracování OCR
                    if (state.isProcessingImage) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            OutlinedTextField(
                value = state.noteText,
                onValueChange = { viewModel.onNoteTextChanged(it) },
                label = { Text("Note text") },
                placeholder = { Text("Enter your note here or take a photo...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 150.dp)
                    .testTag(TestTagAddNoteTextField),
                maxLines = Int.MAX_VALUE,
                singleLine = false
            )
            
            Spacer(modifier = Modifier.height(100.dp)) // Prostor pro FABy
        }
    }
}

private fun createTempImageUri(context: Context): Uri {
    val tempFile = File.createTempFile(
        "note_image_${System.currentTimeMillis()}",
        ".jpg",
        context.cacheDir
    )
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        tempFile
    )
}

private fun processImageWithOCR(
    context: Context,
    imageUri: Uri,
    viewModel: AddNoteViewModel
) {
    try {
        val image = InputImage.fromFilePath(context, imageUri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                // Jednoduchý výstup - ML Kit sám zachová formátování
                val recognizedText = visionText.text
                
                if (recognizedText.isNotBlank()) {
                    viewModel.onTextRecognized(recognizedText)
                } else {
                    Toast.makeText(context, "No text found in image", Toast.LENGTH_SHORT).show()
                    viewModel.onTextRecognitionFailed()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Text recognition failed: ${e.message}", Toast.LENGTH_SHORT).show()
                viewModel.onTextRecognitionFailed()
            }
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to process image: ${e.message}", Toast.LENGTH_SHORT).show()
        viewModel.onTextRecognitionFailed()
    }
}

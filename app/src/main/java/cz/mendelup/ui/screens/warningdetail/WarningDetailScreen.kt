package cz.mendelup.ui.screens.warningdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.mendelup.R
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.navigation.WarningDetailDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarningDetailScreen(
    navigation: INavigationRouter,
    destination: WarningDetailDestination
) {
    val locale = LocalConfiguration.current.locales[0]
    val isEnglish = locale.language == Locale.ENGLISH.language

    val title = if (isEnglish) {
        destination.titleEn ?: destination.titleCz
    } else {
        destination.titleCz ?: destination.titleEn
    } ?: stringResource(R.string.unknown_warning_title)

    val description = if (isEnglish) {
        destination.descriptionEn ?: destination.descriptionCz
    } else {
        destination.descriptionCz ?: destination.descriptionEn
    } ?: ""

    val formattedDate = destination.date?.let { timestamp ->
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", locale)
        dateFormat.format(Date(timestamp))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = stringResource(R.string.warning_detail_title),
                        maxLines = 1
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = { navigation.returnBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )

            // Date and author
            if (formattedDate != null || destination.triggeredByFullName != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val metaInfo = listOfNotNull(formattedDate, destination.triggeredByFullName)
                    .joinToString(" • ")
                Text(
                    text = metaInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full description
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

package cz.mendelup.ui.screens.mealdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import cz.mendelup.BuildConfig
import cz.mendelup.R
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.navigation.MealDetailDestination
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailScreen(
    navigation: INavigationRouter,
    destination: MealDetailDestination
) {
    // Get current locale to determine which language to use
    val currentLocale = Locale.getDefault().language
    val isCzech = currentLocale == "cs" || currentLocale == "cz"
    
    // Get meal name based on device language
    val mealName = if (isCzech) {
        destination.mealNameCz ?: destination.mealNameEn ?: stringResource(R.string.unknown_meal)
    } else {
        destination.mealNameEn ?: destination.mealNameCz ?: stringResource(R.string.unknown_meal)
    }
    
    // Get category name based on device language
    val categoryName = if (isCzech) {
        destination.categoryCz ?: destination.categoryEn
    } else {
        destination.categoryEn ?: destination.categoryCz
    }
    
    // Parse allergen IDs
    val allergenIds = destination.allergenIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
    
    // Parse image IDs
    val imageIds = destination.imageIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = mealName, maxLines = 1) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = { navigation.returnBack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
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
        ) {
            // Image section - use meal ID and image ID for URL
            // Format: {SERVER_URL}food/images/{mealId}/{imageId}
            val firstImageId = imageIds.firstOrNull()
            val imageUrl = if (firstImageId != null) {
                "${BuildConfig.SERVER_URL}food/images/${destination.mealId}/$firstImageId"
            } else {
                null
            }
            val context = LocalContext.current
            
            if (imageUrl != null) {
                val imageLoader = ImageLoader.Builder(context)
                    .components {
                        add(SvgDecoder.Factory())
                    }
                    .build()
                
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = mealName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.failed_to_load_image),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            } else {
                // No image available - show placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_image_available),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Content section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Meal name
                Text(
                    text = mealName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Category
                if (categoryName != null) {
                    InfoRow(
                        label = stringResource(R.string.meal_category),
                        value = categoryName
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                // Availability
                InfoRow(
                    label = stringResource(R.string.meal_availability),
                    value = if (destination.available) {
                        stringResource(R.string.meal_available)
                    } else {
                        stringResource(R.string.meal_not_available)
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Prices section
                Text(
                    text = stringResource(R.string.meal_prices),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        destination.priceStudent?.let { price ->
                            PriceRow(
                                label = stringResource(R.string.price_type_student),
                                price = "${price.toInt()} Kč"
                            )
                        }
                        destination.priceExternal?.let { price ->
                            PriceRow(
                                label = stringResource(R.string.price_type_external),
                                price = "${price.toInt()} Kč"
                            )
                        }
                        destination.priceTeacher?.let { price ->
                            PriceRow(
                                label = stringResource(R.string.price_type_teacher),
                                price = "${price.toInt()} Kč"
                            )
                        }
                        if (destination.priceStudent == null && destination.priceExternal == null && destination.priceTeacher == null) {
                            Text(
                                text = stringResource(R.string.price_not_available),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Allergens section
                Text(
                    text = stringResource(R.string.meal_allergens_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                if (allergenIds.isNotEmpty()) {
                    Text(
                        text = allergenIds.joinToString(", "),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.meal_allergens_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.no_allergens),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PriceRow(label: String, price: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = price,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

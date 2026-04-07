package cz.mendelup.ui.screens.menu

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.R
import cz.mendelup.model.MenuDay
import cz.mendelup.model.MenuItem
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    navigation: INavigationRouter,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val currentLocale = Locale.getDefault().language
    val isCzech = currentLocale == "cs" || currentLocale == "cz"
    
    // Show toast message
    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    BaseScreen(
        topBarText = stringResource(R.string.menu_title),
        showLoading = state.loading
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Facility Selector with label
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.choose_facility),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    val selectedFacility = state.facilities.find { it.id == state.selectedFacilityId }
                    val selectedFacilityName = if (isCzech) {
                        selectedFacility?.name
                    } else {
                        selectedFacility?.nameEn ?: selectedFacility?.name
                    } ?: stringResource(R.string.select_facility)
                    OutlinedTextField(
                        value = selectedFacilityName,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        state.facilities.forEach { facility ->
                            val facilityDisplayName = if (isCzech) {
                                facility.name
                            } else {
                                facility.nameEn
                            }
                            DropdownMenuItem(
                                text = { Text(facilityDisplayName) },
                                onClick = {
                                    viewModel.onFacilitySelected(facility.id)
                                    expanded = false
                                },
                                colors = MenuDefaults.itemColors(
                                    textColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Menu Content
            if (state.menuDays.isEmpty() && !state.loading) {
                if (state.error != null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.error ?: stringResource(R.string.unknown_error),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = stringResource(R.string.no_menu_available))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.menuDays.forEach { menuDay ->
                        item {
                            MenuDaySection(
                                menuDay = menuDay,
                                plannedMealKeys = state.plannedMealKeys,
                                onMealClick = { menuItem ->
                                    navigation.navigateToMealDetail(menuItem)
                                },
                                onAddToPlan = { menuItem ->
                                    viewModel.addMealToPlan(menuItem, menuDay.date)
                                },
                                onRemoveFromPlan = { menuItem ->
                                    viewModel.removeMealFromPlan(menuItem.meal.id, menuDay.date)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuDaySection(
    menuDay: MenuDay,
    plannedMealKeys: Set<String>,
    onMealClick: (MenuItem) -> Unit,
    onAddToPlan: (MenuItem) -> Unit,
    onRemoveFromPlan: (MenuItem) -> Unit
) {
    val dateMillis = if (menuDay.date < 100_000_000_000L) menuDay.date * 1000 else menuDay.date
    val date = Date(dateMillis)
    val formatter = SimpleDateFormat("dd. MM. yyyy", Locale.getDefault())
    val otherCategory = stringResource(R.string.other_category)
    
    // Map API English category names to string resource translations
    val categoryTranslations = mapOf(
        "Soups" to stringResource(R.string.category_soups),
        "Main dishes" to stringResource(R.string.category_main_dishes),
        "Desserts" to stringResource(R.string.category_desserts),
        "Salads" to stringResource(R.string.category_salads),
        "Side dishes" to stringResource(R.string.category_side_dishes),
        "Drinks" to stringResource(R.string.category_drinks),
        "Starters" to stringResource(R.string.category_starters),
        "Specials" to stringResource(R.string.category_specials)
    )

    Column {
        // Date header - same style as MealPlan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.menu_for_date, formatter.format(date)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))

        // Group items by English category name from API
        val groupedItems = menuDay.menuItems.groupBy { menuItem ->
            menuItem.meal.category?.localizedAttributes?.en?.name
                ?: otherCategory
        }

        groupedItems.forEach { (apiCategory, items) ->
            // Translate category using local string resources
            val translatedCategory = categoryTranslations[apiCategory] ?: apiCategory
            MenuCategorySection(
                categoryName = translatedCategory,
                items = items,
                menuDate = dateMillis,
                plannedMealKeys = plannedMealKeys,
                onMealClick = onMealClick,
                onAddToPlan = onAddToPlan,
                onRemoveFromPlan = onRemoveFromPlan
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MenuCategorySection(
    categoryName: String,
    items: List<MenuItem>,
    menuDate: Long,
    plannedMealKeys: Set<String>,
    onMealClick: (MenuItem) -> Unit,
    onAddToPlan: (MenuItem) -> Unit,
    onRemoveFromPlan: (MenuItem) -> Unit
) {
    Column {
        // Category header
        Text(
            text = categoryName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Menu items
        items.forEach { menuItem ->
            val isPlanned = plannedMealKeys.contains("${menuItem.meal.id}_${menuDate}")
            MenuItemCard(
                menuItem = menuItem,
                isPlanned = isPlanned,
                onClick = { onMealClick(menuItem) },
                onAddToPlan = { onAddToPlan(menuItem) },
                onRemoveFromPlan = { onRemoveFromPlan(menuItem) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun MenuItemCard(
    menuItem: MenuItem,
    isPlanned: Boolean = false,
    onClick: () -> Unit,
    onAddToPlan: () -> Unit,
    onRemoveFromPlan: () -> Unit = {}
) {
    // Log meal info for debugging
    android.util.Log.d("MealInfo", "ID: ${menuItem.meal.id}, Name: ${menuItem.meal.localizedAttributes?.cz?.name ?: menuItem.meal.localizedAttributes?.en?.name}")
    
    // Get current locale to determine which language to use from API
    val currentLocale = Locale.getDefault().language
    val isCzech = currentLocale == "cs" || currentLocale == "cz"
    
    // Get meal name based on device language
    val mealName = if (isCzech) {
        menuItem.meal.localizedAttributes?.cz?.name
            ?: menuItem.meal.localizedAttributes?.en?.name
            ?: stringResource(R.string.unknown_meal)
    } else {
        menuItem.meal.localizedAttributes?.en?.name
            ?: menuItem.meal.localizedAttributes?.cz?.name
            ?: stringResource(R.string.unknown_meal)
    }

    // Build price text
    val priceText = when {
        menuItem.price?.student != null -> stringResource(R.string.price_label, menuItem.price.student.toInt())
        menuItem.price?.external != null -> stringResource(R.string.price_label, menuItem.price.external.toInt())
        else -> stringResource(R.string.price_not_available)
    }

    // Build allergens text
    val allergensText = menuItem.meal.allergenIds?.let { allergenIds ->
        if (allergenIds.isNotEmpty()) {
            stringResource(R.string.allergens, allergenIds.joinToString(", "))
        } else {
            stringResource(R.string.no_allergens)
        }
    } ?: stringResource(R.string.no_allergens)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Meal name
                    Text(
                        text = mealName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Price - bold
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Allergens
                    Text(
                        text = allergensText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (isPlanned) {
                    Button(
                        onClick = onRemoveFromPlan,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.remove_from_plan))
                    }
                } else {
                    Button(
                        onClick = onAddToPlan,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.add_to_plan))
                    }
                }
            }
        }
    }
}

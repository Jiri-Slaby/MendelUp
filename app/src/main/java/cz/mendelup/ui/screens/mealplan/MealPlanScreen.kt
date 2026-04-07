package cz.mendelup.ui.screens.mealplan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.R
import cz.mendelup.model.database.PlannedMeal
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val TestTagMealPlanLazyList = "TestTagMealPlanLazyList"
const val TestTagMealPlanEmptyState = "TestTagMealPlanEmptyState"
const val TestTagMealPlanItem = "TestTagMealPlanItem"
const val TestTagMealPlanDeleteButton = "TestTagMealPlanDeleteButton"

@Composable
fun MealPlanScreen(
    navigation: INavigationRouter,
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    
    BaseScreen(
        topBarText = stringResource(R.string.nav_meal_plan),
        showLoading = state.isLoading
    ) { paddingValues ->
        if (state.plannedMeals.isEmpty() && !state.isLoading) {
            // Empty state
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .testTag(TestTagMealPlanEmptyState),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No meals planned",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add meals from Menu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            // Group meals by date
            val mealsByDate = state.plannedMeals.groupBy { meal ->
                val date = Date(meal.menuDate)
                SimpleDateFormat("dd. MM. yyyy", Locale.getDefault()).format(date)
            }
            
            val currentLocale = Locale.getDefault().language
            val isCzech = currentLocale == "cs" || currentLocale == "cz"
            
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .testTag(TestTagMealPlanLazyList),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                mealsByDate.forEach { (dateStr, meals) ->
                    // Date header
                    item {
                        DateHeader(dateStr = dateStr)
                    }
                    
                    // Group by category - use translated name based on locale
                    val mealsByCategory = meals.groupBy { meal ->
                        if (isCzech) {
                            meal.categoryName ?: "Ostatní"
                        } else {
                            meal.categoryNameEn ?: meal.categoryName ?: "Other"
                        }
                    }
                    
                    mealsByCategory.forEach { (category, categoryMeals) ->
                        item {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        
                        items(categoryMeals, key = { it.id }) { meal ->
                            PlannedMealCard(
                                meal = meal,
                                onClick = { navigation.navigateToPlannedMealDetail(meal) },
                                onRemove = { viewModel.removeMeal(meal) }
                            )
                        }
                    }
                    
                    // Spacer between days
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DateHeader(dateStr: String) {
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
            text = dateStr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun PlannedMealCard(
    meal: PlannedMeal,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val currentLocale = Locale.getDefault().language
    val isCzech = currentLocale == "cs" || currentLocale == "cz"
    
    val mealName = if (isCzech) {
        meal.mealName
    } else {
        meal.mealNameEn ?: meal.mealName
    }
    
    val facilityName = if (isCzech) {
        meal.facilityName
    } else {
        meal.facilityNameEn ?: meal.facilityName
    }
    
    val priceText = when {
        meal.priceStudent != null -> "${meal.priceStudent.toInt()} Kč"
        meal.priceExternal != null -> "${meal.priceExternal.toInt()} Kč"
        else -> ""
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Meal name
                Text(
                    text = mealName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Facility and price
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = facilityName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    if (priceText.isNotEmpty()) {
                        Text(
                            text = " • ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = priceText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                // Allergens
                meal.allergenIds?.let { allergens ->
                    if (allergens.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Allergens: $allergens",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

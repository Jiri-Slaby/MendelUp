package cz.mendelup.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Hráškově zelená paleta - Light
val PeaGreenPrimary = Color(0xFF7CB342)          // Hlavní hráškově zelená
val PeaGreenPrimaryDark = Color(0xFF558B2F)      // Tmavší varianta
val PeaGreenPrimaryLight = Color(0xFF9CCC65)     // Světlejší varianta
val PeaGreenSecondary = Color(0xFF8BC34A)        // Sekundární zelená
val PeaGreenTertiary = Color(0xFFCDDC39)         // Limetkově žlutá

// Hráškově zelená paleta - Dark
val PeaGreenPrimaryNight = Color(0xFF9CCC65)     // Světlejší pro dark mode
val PeaGreenSecondaryNight = Color(0xFFAED581)   // Sekundární pro dark mode

// Kontejnery
val PeaGreenContainer = Color(0xFFDCEDC8)        // Světlý kontejner
val PeaGreenContainerDark = Color(0xFF33691E)    // Tmavý kontejner

// Povrchy
val SurfaceLight = Color(0xFFFAFDF6)             // Lehce zelený nádech
val SurfaceDark = Color(0xFF1A1C18)              // Tmavý povrch
val SurfaceVariantLight = Color(0xFFE8F5E9)      // Varianta povrchu
val SurfaceVariantDark = Color(0xFF2E312A)       // Tmavá varianta

// Chyby
val ErrorColor = Color(0xFFBA1A1A)
val ErrorColorDark = Color(0xFFFFB4AB)

// Text
val OnPrimaryLight = Color.White
val OnPrimaryDark = Color(0xFF1A3700)
val OnSurfaceLight = Color(0xFF1A1C18)
val OnSurfaceDark = Color(0xFFE3E3DC)

@Composable
fun primaryColor() = PeaGreenPrimary

@Composable
fun secondaryColor() = PeaGreenSecondary

@Composable
fun textPrimaryColor() = if (isSystemInDarkTheme()) OnSurfaceDark else OnSurfaceLight

@Composable
fun textSecondaryColor() = if (isSystemInDarkTheme()) Color(0xFFB0B0A8) else Color(0xFF5C5F58)


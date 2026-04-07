package cz.mendelup.ui.activities

sealed class SplashScreenUiState {
    object Default : SplashScreenUiState()
    object ShowLogin : SplashScreenUiState()
    object ContinueToApp : SplashScreenUiState()
}

package cz.mendelup.ui.screens.detail

import cz.mendelup.ui.screens.list.ListOfPetsScreenError
import java.io.Serializable

data class PetDetailScreenUIState(
    var loading: Boolean = true,
    var error: Int? = null)

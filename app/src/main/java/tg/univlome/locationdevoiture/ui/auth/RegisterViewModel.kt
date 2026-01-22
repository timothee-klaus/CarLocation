package tg.univlome.locationdevoiture.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tg.univlome.locationdevoiture.data.model.Address
import tg.univlome.locationdevoiture.data.model.User
import tg.univlome.locationdevoiture.data.repository.AuthRepository
import tg.univlome.locationdevoiture.domain.util.Result

/**
 * ViewModel pour l'écran d'inscription
 */
class RegisterViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    /**
     * Inscription d'un nouvel utilisateur
     */
    fun register(
        email: String,
        password: String,
        confirmPassword: String,
        firstName: String,
        lastName: String,
        phone: String,
        acceptedTerms: Boolean
    ) {
        viewModelScope.launch {
            // Validation
            val validationError = validateRegistrationData(
                email, password, confirmPassword, firstName, lastName, phone, acceptedTerms
            )

            if (validationError != null) {
                _uiState.value = _uiState.value.copy(error = validationError)
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Créer l'utilisateur
            val user = User(
                email = email.trim(),
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phone = phone.trim(),
                address = Address()
            )

            when (val result = repository.register(user, password)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegistrationSuccessful = true
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Result.Loading -> {
                    // État déjà géré
                }
            }
        }
    }

    /**
     * Valider les données d'inscription
     */
    private fun validateRegistrationData(
        email: String,
        password: String,
        confirmPassword: String,
        firstName: String,
        lastName: String,
        phone: String,
        acceptedTerms: Boolean
    ): String? {
        return when {
            firstName.isBlank() -> "Le prénom est requis"
            lastName.isBlank() -> "Le nom est requis"
            email.isBlank() -> "L'email est requis"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                "Email invalide"
            phone.isBlank() -> "Le numéro de téléphone est requis"
            password.isBlank() -> "Le mot de passe est requis"
            password.length < 8 ->
                "Le mot de passe doit contenir au moins 8 caractères"
            password != confirmPassword ->
                "Les mots de passe ne correspondent pas"
            !acceptedTerms ->
                "Vous devez accepter les conditions générales d'utilisation"
            else -> null
        }
    }

    /**
     * Réinitialiser l'état d'erreur
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * État de l'interface utilisateur pour l'écran d'inscription
 */
data class RegisterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistrationSuccessful: Boolean = false
)

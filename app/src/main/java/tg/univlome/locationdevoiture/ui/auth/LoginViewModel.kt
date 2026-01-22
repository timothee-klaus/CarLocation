package tg.univlome.locationdevoiture.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tg.univlome.locationdevoiture.data.repository.AuthRepository
import tg.univlome.locationdevoiture.domain.util.Result

/**
 * ViewModel pour l'écran de connexion
 */
class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /**
     * Connexion de l'utilisateur
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = repository.login(email.trim(), password)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccessful = true,
                        user = result.data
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
     * Réinitialiser le mot de passe
     */
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = repository.resetPassword(email.trim())) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        resetPasswordEmailSent = true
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
     * Vérifier si l'utilisateur est déjà connecté
     */
    fun checkAuthState() {
        viewModelScope.launch {
            if (repository.isUserLoggedIn()) {
                when (val result = repository.getCurrentUser()) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoginSuccessful = true,
                            user = result.data
                        )
                    }
                    else -> {
                        // L'utilisateur n'est pas connecté
                    }
                }
            }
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
 * État de l'interface utilisateur pour l'écran de connexion
 */
data class LoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoginSuccessful: Boolean = false,
    val resetPasswordEmailSent: Boolean = false,
    val user: tg.univlome.locationdevoiture.data.model.User? = null
)

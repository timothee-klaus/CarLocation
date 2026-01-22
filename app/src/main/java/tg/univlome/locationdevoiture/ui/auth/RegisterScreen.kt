package tg.univlome.locationdevoiture.ui.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import tg.univlome.locationdevoiture.ui.components.*

/**
 * Écran d'inscription magnifique et extravagant
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }

    // Navigation automatique après inscription réussie
    LaunchedEffect(uiState.isRegistrationSuccessful) {
        if (uiState.isRegistrationSuccessful) {
            onRegisterSuccess()
        }
    }

    val isDarkTheme = isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isDarkTheme) {
                        listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF2A2A2A)
                        )
                    } else {
                        listOf(
                            Color(0xFFF5F5F5),
                            Color(0xFFFFFFFF)
                        )
                    }
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Appbar personnalisée
            TopAppBar(
                title = {
                    Text(
                        "Créer un compte",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            // Contenu scrollable
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // En-tête
                AuthHeader(
                    title = "Prêt à l'aventure ?",
                    subtitle = "Complétez votre profil pour commencer",
                    icon = "✨"
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Prénom
                ModernAuthTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = "Prénom",
                    icon = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    isError = uiState.error != null && firstName.isNotBlank()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Nom
                ModernAuthTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = "Nom",
                    icon = Icons.Default.Person,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    isError = uiState.error != null && lastName.isNotBlank()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Email
                ModernAuthTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Adresse email",
                    icon = Icons.Default.Email,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    isError = uiState.error != null && email.isNotBlank()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Téléphone
                ModernAuthTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Numéro de téléphone",
                    icon = Icons.Default.Phone,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    isError = uiState.error != null && phone.isNotBlank()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Mot de passe
                ModernAuthTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Mot de passe",
                    icon = Icons.Default.Lock,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = if (isDarkTheme) Color(0xFFB0B0B0) else Color(0xFF9E9E9E),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    isError = uiState.error != null && password.isNotBlank()
                )

                // Indicateur de force du mot de passe
                if (password.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    PasswordStrengthIndicator(
                        password = password,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Confirmation mot de passe
                ModernAuthTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Confirmer le mot de passe",
                    icon = Icons.Default.Lock,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                if (confirmPasswordVisible) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = if (isDarkTheme) Color(0xFFB0B0B0) else Color(0xFF9E9E9E),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    isError = password != confirmPassword && confirmPassword.isNotEmpty()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Message d'erreur animé
                if (uiState.error != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkTheme) Color(0xFF5F2C2C) else Color(0xFFFFEBEE)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "⚠️",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                uiState.error!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Checkbox acceptation
                AcceptanceCheckbox(
                    text = "J'accepte les conditions d'utilisation et la politique de confidentialité",
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Bouton d'inscription
                PremiumAuthButton(
                    text = "S'inscrire maintenant",
                    onClick = {
                        if (password == confirmPassword && acceptedTerms) {
                            viewModel.register(
                                email = email,
                                password = password,
                                confirmPassword = confirmPassword,
                                firstName = firstName,
                                lastName = lastName,
                                phone = phone,
                                acceptedTerms = acceptedTerms
                            )
                        }
                    },
                    enabled = firstName.isNotBlank() &&
                             lastName.isNotBlank() &&
                             email.isNotBlank() &&
                             phone.isNotBlank() &&
                             password.isNotBlank() &&
                             password == confirmPassword &&
                             acceptedTerms &&
                             !uiState.isLoading,
                    loading = uiState.isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Lien vers connexion
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vous avez déjà un compte ? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkTheme) Color(0xFFB0B0B0) else Color(0xFF616161)
                    )

                    TextButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            "Se connecter",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

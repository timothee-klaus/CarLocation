package tg.univlome.locationdevoiture.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import tg.univlome.locationdevoiture.data.model.User
import tg.univlome.locationdevoiture.domain.util.Result

/**
 * Repository pour la gestion de l'authentification et des utilisateurs
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Connexion avec email et mot de passe
     */
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return Result.Error("Email et mot de passe requis")
            }

            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid
                ?: return Result.Error("Erreur lors de la connexion")

            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            val user = userDoc.toObject(User::class.java)
                ?: return Result.Error("Utilisateur introuvable")

            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(
                message = when {
                    e.message?.contains("password") == true -> "Email ou mot de passe incorrect"
                    e.message?.contains("network") == true -> "Erreur de connexion réseau"
                    else -> "Erreur lors de la connexion"
                },
                exception = e
            )
        }
    }

    /**
     * Inscription d'un nouvel utilisateur
     */
    suspend fun register(user: User, password: String): Result<String> {
        return try {
            // Validation
            if (user.email.isBlank() || password.isBlank()) {
                return Result.Error("Email et mot de passe requis")
            }

            if (password.length < 8) {
                return Result.Error("Le mot de passe doit contenir au moins 8 caractères")
            }

            if (user.firstName.isBlank() || user.lastName.isBlank()) {
                return Result.Error("Prénom et nom requis")
            }

            if (user.phone.isBlank()) {
                return Result.Error("Numéro de téléphone requis")
            }

            // Créer le compte Firebase Auth
            val authResult = auth.createUserWithEmailAndPassword(user.email, password).await()
            val userId = authResult.user?.uid
                ?: return Result.Error("Erreur lors de la création du compte")

            // Créer le document utilisateur dans Firestore
            val newUser = user.copy(userId = userId)
            firestore.collection("users")
                .document(userId)
                .set(newUser)
                .await()

            Result.Success(userId)
        } catch (e: Exception) {
            Result.Error(
                message = when {
                    e.message?.contains("already in use") == true -> "Cet email est déjà utilisé"
                    e.message?.contains("invalid-email") == true -> "Email invalide"
                    e.message?.contains("weak-password") == true -> "Mot de passe trop faible"
                    else -> "Erreur lors de l'inscription"
                },
                exception = e
            )
        }
    }

    /**
     * Réinitialisation du mot de passe
     */
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            if (email.isBlank()) {
                return Result.Error("Email requis")
            }

            auth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de l'envoi de l'email de réinitialisation",
                exception = e
            )
        }
    }

    /**
     * Déconnexion
     */
    fun logout() {
        auth.signOut()
    }

    /**
     * Récupérer l'utilisateur courant
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    /**
     * Vérifier si l'utilisateur est connecté
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Récupérer les informations de l'utilisateur courant
     */
    suspend fun getCurrentUser(): Result<User> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.Error("Utilisateur non connecté")

            val userDoc = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            val user = userDoc.toObject(User::class.java)
                ?: return Result.Error("Utilisateur introuvable")

            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération de l'utilisateur",
                exception = e
            )
        }
    }

    /**
     * Mettre à jour les informations de l'utilisateur
     */
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
                ?: return Result.Error("Utilisateur non connecté")

            firestore.collection("users")
                .document(userId)
                .set(user)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la mise à jour du profil",
                exception = e
            )
        }
    }
}

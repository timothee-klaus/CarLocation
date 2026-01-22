package tg.univlome.locationdevoiture.data.model

import com.google.firebase.Timestamp

/**
 * Modèle de données pour un utilisateur
 */
data class User(
    val userId: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val address: Address = Address(),
    val profileImageUrl: String? = null,
    val driverLicenseUrl: String? = null,
    val idCardUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    fun getFullName(): String = "$firstName $lastName"

    fun getInitials(): String {
        val firstInitial = firstName.firstOrNull()?.uppercaseChar() ?: ""
        val lastInitial = lastName.firstOrNull()?.uppercaseChar() ?: ""
        return "$firstInitial$lastInitial"
    }

    fun hasCompleteDocuments(): Boolean {
        return driverLicenseUrl != null && idCardUrl != null
    }
}

/**
 * Adresse de l'utilisateur
 */
data class Address(
    val street: String = "",
    val city: String = "",
    val postalCode: String = "",
    val country: String = "Togo"
) {
    fun getFullAddress(): String {
        return buildString {
            if (street.isNotBlank()) append("$street, ")
            if (city.isNotBlank()) append("$city ")
            if (postalCode.isNotBlank()) append(postalCode)
        }
    }

    fun isEmpty(): Boolean = street.isBlank() && city.isBlank() && postalCode.isBlank()
}

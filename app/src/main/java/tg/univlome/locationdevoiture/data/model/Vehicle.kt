package tg.univlome.locationdevoiture.data.model

import com.google.firebase.Timestamp

/**
 * Modèle de données pour un véhicule
 */
data class Vehicle(
    val vehicleId: String = "",
    val brand: String = "",
    val model: String = "",
    val year: Int = 0,
    val category: VehicleCategory = VehicleCategory.ECONOMIQUE,
    val licensePlate: String = "",
    val color: String = "",
    val seats: Int = 5,
    val transmission: TransmissionType = TransmissionType.MANUELLE,
    val fuelType: FuelType = FuelType.ESSENCE,
    val mileage: Int = 0,
    val pricePerDay: Double = 0.0,
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val features: List<String> = emptyList(),
    val status: VehicleStatus = VehicleStatus.DISPONIBLE,
    val isAvailable: Boolean = true,
    val location: String = "Agence principale",
    val createdAt: Timestamp = Timestamp.now()
) {
    fun getDisplayName(): String = "$brand $model"

    fun getMainImage(): String = imageUrls.firstOrNull() ?: ""

    fun getPriceFormatted(): String = "${pricePerDay.toInt()}€/jour"

    fun getCategoryString(): String = category.displayName

    fun getTransmissionString(): String = transmission.displayName

    fun getFuelTypeString(): String = fuelType.displayName
}

/**
 * Catégories de véhicules
 */
enum class VehicleCategory(val displayName: String) {
    ECONOMIQUE("Économique"),
    SUV("SUV"),
    LUXE("Luxe"),
    UTILITAIRE("Utilitaire");

    companion object {
        fun fromString(value: String): VehicleCategory {
            return values().find { it.displayName == value } ?: ECONOMIQUE
        }
    }
}

/**
 * Types de transmission
 */
enum class TransmissionType(val displayName: String) {
    MANUELLE("Manuelle"),
    AUTOMATIQUE("Automatique");

    companion object {
        fun fromString(value: String): TransmissionType {
            return values().find { it.displayName == value } ?: MANUELLE
        }
    }
}

/**
 * Types de carburant
 */
enum class FuelType(val displayName: String) {
    ESSENCE("Essence"),
    DIESEL("Diesel"),
    HYBRIDE("Hybride"),
    ELECTRIQUE("Électrique");

    companion object {
        fun fromString(value: String): FuelType {
            return values().find { it.displayName == value } ?: ESSENCE
        }
    }
}

/**
 * Statuts de véhicule
 */
enum class VehicleStatus(val displayName: String) {
    DISPONIBLE("Disponible"),
    LOUE("Loué"),
    EN_MAINTENANCE("En maintenance"),
    INDISPONIBLE("Indisponible");

    companion object {
        fun fromString(value: String): VehicleStatus {
            return values().find { it.displayName == value } ?: DISPONIBLE
        }
    }
}

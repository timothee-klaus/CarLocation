package tg.univlome.locationdevoiture.data.model

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Modèle de données pour une réservation
 */
data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val startDate: Timestamp = Timestamp.now(),
    val endDate: Timestamp = Timestamp.now(),
    val pickupLocation: String = "",
    val returnLocation: String = "",
    val durationDays: Int = 0,
    val options: BookingOptions = BookingOptions(),
    val basePrice: Double = 0.0,
    val optionsPrice: Double = 0.0,
    val totalPrice: Double = 0.0,
    val startInspection: Inspection? = null,
    val endInspection: Inspection? = null,
    val status: BookingStatus = BookingStatus.EN_ATTENTE,
    val createdAt: Timestamp = Timestamp.now()
) {
    fun getBookingNumber(): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.FRENCH)
        val date = dateFormat.format(createdAt.toDate())
        val suffix = bookingId.takeLast(3).uppercase()
        return "RES-$date-$suffix"
    }

    fun getStatusString(): String = status.displayName

    fun getFormattedDateRange(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
        val start = dateFormat.format(startDate.toDate())
        val end = dateFormat.format(endDate.toDate())
        return "$start - $end"
    }

    fun getTotalPriceFormatted(): String = "${totalPrice.toInt()}€"

    fun canBeCancelled(): Boolean {
        return status == BookingStatus.EN_ATTENTE || status == BookingStatus.CONFIRMEE
    }

    fun canBeModified(): Boolean {
        return status == BookingStatus.EN_ATTENTE || status == BookingStatus.CONFIRMEE
    }

    fun needsStartInspection(): Boolean {
        return status == BookingStatus.CONFIRMEE && startInspection == null
    }

    fun needsEndInspection(): Boolean {
        return status == BookingStatus.EN_COURS && endInspection == null
    }
}

/**
 * Options de réservation
 */
data class BookingOptions(
    val needsGPS: Boolean = false,
    val needsBabySeat: Boolean = false,
    val extraDriver: Boolean = false,
    val extraInsurance: Boolean = false
) {
    companion object {
        const val GPS_PRICE = 5.0
        const val BABY_SEAT_PRICE = 3.0
        const val EXTRA_DRIVER_PRICE = 10.0
        const val EXTRA_INSURANCE_PRICE = 15.0
    }

    fun calculateTotalPrice(durationDays: Int): Double {
        var total = 0.0
        if (needsGPS) total += GPS_PRICE * durationDays
        if (needsBabySeat) total += BABY_SEAT_PRICE * durationDays
        if (extraDriver) total += EXTRA_DRIVER_PRICE * durationDays
        if (extraInsurance) total += EXTRA_INSURANCE_PRICE * durationDays
        return total
    }

    fun getSelectedOptions(): List<String> {
        val options = mutableListOf<String>()
        if (needsGPS) options.add("GPS (+${GPS_PRICE}€/jour)")
        if (needsBabySeat) options.add("Siège bébé (+${BABY_SEAT_PRICE}€/jour)")
        if (extraDriver) options.add("Conducteur supplémentaire (+${EXTRA_DRIVER_PRICE}€/jour)")
        if (extraInsurance) options.add("Assurance complémentaire (+${EXTRA_INSURANCE_PRICE}€/jour)")
        return options
    }
}

/**
 * Inspection du véhicule (état des lieux)
 */
data class Inspection(
    val mileage: Int = 0,
    val fuelLevel: Int = 0, // 0-100
    val photoUrls: List<String> = emptyList(), // 6 photos minimum
    val checklist: InspectionChecklist = InspectionChecklist(),
    val remarks: String = "",
    val timestamp: Timestamp = Timestamp.now()
) {
    fun isComplete(): Boolean {
        return photoUrls.size >= 6 && checklist.isComplete()
    }

    fun getFuelLevelPercentage(): String = "$fuelLevel%"
}

/**
 * Checklist d'inspection
 */
data class InspectionChecklist(
    val bodyworkOk: Boolean = false,
    val windshieldOk: Boolean = false,
    val lightsOk: Boolean = false,
    val tiresOk: Boolean = false,
    val seatsClean: Boolean = false,
    val dashboardOk: Boolean = false,
    val registrationPresent: Boolean = false,
    val insurancePresent: Boolean = false
) {
    fun isComplete(): Boolean {
        return bodyworkOk && windshieldOk && lightsOk && tiresOk &&
                seatsClean && dashboardOk && registrationPresent && insurancePresent
    }

    fun getCheckedItemsCount(): Int {
        var count = 0
        if (bodyworkOk) count++
        if (windshieldOk) count++
        if (lightsOk) count++
        if (tiresOk) count++
        if (seatsClean) count++
        if (dashboardOk) count++
        if (registrationPresent) count++
        if (insurancePresent) count++
        return count
    }

    fun getTotalItemsCount(): Int = 8
}

/**
 * Statuts de réservation
 */
enum class BookingStatus(val displayName: String) {
    EN_ATTENTE("En attente"),
    CONFIRMEE("Confirmée"),
    EN_COURS("En cours"),
    TERMINEE("Terminée"),
    ANNULEE("Annulée");

    companion object {
        fun fromString(value: String): BookingStatus {
            return values().find { it.displayName == value } ?: EN_ATTENTE
        }
    }
}

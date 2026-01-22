package tg.univlome.locationdevoiture.domain.util

import tg.univlome.locationdevoiture.data.model.BookingOptions
import java.util.concurrent.TimeUnit

/**
 * Utilitaire pour calculer les prix des réservations
 */
object PriceCalculator {

    /**
     * Calcule le nombre de jours entre deux timestamps
     */
    fun calculateDurationDays(startMillis: Long, endMillis: Long): Int {
        val diffMillis = endMillis - startMillis
        val days = TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()
        return if (days > 0) days else 1 // Minimum 1 jour
    }

    /**
     * Calcule le prix de base pour une réservation
     */
    fun calculateBasePrice(pricePerDay: Double, durationDays: Int): Double {
        return pricePerDay * durationDays
    }

    /**
     * Calcule le prix des options
     */
    fun calculateOptionsPrice(options: BookingOptions, durationDays: Int): Double {
        return options.calculateTotalPrice(durationDays)
    }

    /**
     * Calcule le prix total d'une réservation
     */
    fun calculateTotalPrice(
        pricePerDay: Double,
        durationDays: Int,
        options: BookingOptions
    ): Double {
        val basePrice = calculateBasePrice(pricePerDay, durationDays)
        val optionsPrice = calculateOptionsPrice(options, durationDays)
        return basePrice + optionsPrice
    }

    /**
     * Génère un récapitulatif détaillé du prix
     */
    fun generatePriceSummary(
        pricePerDay: Double,
        durationDays: Int,
        options: BookingOptions
    ): PriceSummary {
        val basePrice = calculateBasePrice(pricePerDay, durationDays)
        val optionsPrice = calculateOptionsPrice(options, durationDays)
        val totalPrice = basePrice + optionsPrice

        val optionsDetails = mutableListOf<OptionPrice>()

        if (options.needsGPS) {
            optionsDetails.add(
                OptionPrice(
                    name = "GPS",
                    pricePerDay = BookingOptions.GPS_PRICE,
                    durationDays = durationDays,
                    total = BookingOptions.GPS_PRICE * durationDays
                )
            )
        }

        if (options.needsBabySeat) {
            optionsDetails.add(
                OptionPrice(
                    name = "Siège bébé",
                    pricePerDay = BookingOptions.BABY_SEAT_PRICE,
                    durationDays = durationDays,
                    total = BookingOptions.BABY_SEAT_PRICE * durationDays
                )
            )
        }

        if (options.extraDriver) {
            optionsDetails.add(
                OptionPrice(
                    name = "Conducteur supplémentaire",
                    pricePerDay = BookingOptions.EXTRA_DRIVER_PRICE,
                    durationDays = durationDays,
                    total = BookingOptions.EXTRA_DRIVER_PRICE * durationDays
                )
            )
        }

        if (options.extraInsurance) {
            optionsDetails.add(
                OptionPrice(
                    name = "Assurance complémentaire",
                    pricePerDay = BookingOptions.EXTRA_INSURANCE_PRICE,
                    durationDays = durationDays,
                    total = BookingOptions.EXTRA_INSURANCE_PRICE * durationDays
                )
            )
        }

        return PriceSummary(
            pricePerDay = pricePerDay,
            durationDays = durationDays,
            basePrice = basePrice,
            optionsDetails = optionsDetails,
            optionsPrice = optionsPrice,
            totalPrice = totalPrice
        )
    }
}

/**
 * Récapitulatif détaillé du prix
 */
data class PriceSummary(
    val pricePerDay: Double,
    val durationDays: Int,
    val basePrice: Double,
    val optionsDetails: List<OptionPrice>,
    val optionsPrice: Double,
    val totalPrice: Double
)

/**
 * Prix d'une option individuelle
 */
data class OptionPrice(
    val name: String,
    val pricePerDay: Double,
    val durationDays: Int,
    val total: Double
)

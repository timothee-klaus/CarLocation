package tg.univlome.locationdevoiture.navigation

/**
 * Routes de navigation de l'application
 */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val VEHICLES = "vehicles"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val CREATE_BOOKING = "create_booking/{vehicleId}"
    const val BOOKING_CONFIRMATION = "booking_confirmation/{bookingId}"
    const val MY_BOOKINGS = "my_bookings"
    const val BOOKING_DETAIL = "booking_detail/{bookingId}"
    const val INSPECTION = "inspection/{bookingId}/{type}"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val DOCUMENTS = "documents"
    const val CONTACT = "contact"

    /**
     * Créer une route avec paramètres
     */
    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
    fun createBooking(vehicleId: String) = "create_booking/$vehicleId"
    fun bookingConfirmation(bookingId: String) = "booking_confirmation/$bookingId"
    fun bookingDetail(bookingId: String) = "booking_detail/$bookingId"
    fun inspection(bookingId: String, type: String) = "inspection/$bookingId/$type"
}

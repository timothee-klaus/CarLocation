package tg.univlome.locationdevoiture.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import tg.univlome.locationdevoiture.data.model.Booking
import tg.univlome.locationdevoiture.data.model.BookingStatus
import tg.univlome.locationdevoiture.domain.util.Result
import java.util.UUID

/**
 * Repository pour la gestion des réservations
 */
class BookingRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Créer une nouvelle réservation
     */
    suspend fun createBooking(booking: Booking): Result<String> {
        return try {
            // Générer un ID unique pour la réservation
            val bookingId = UUID.randomUUID().toString()
            val newBooking = booking.copy(
                bookingId = bookingId,
                createdAt = Timestamp.now()
            )

            // Sauvegarder la réservation
            firestore.collection("bookings")
                .document(bookingId)
                .set(newBooking)
                .await()

            Result.Success(bookingId)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la création de la réservation",
                exception = e
            )
        }
    }

    /**
     * Récupérer une réservation par son ID
     */
    suspend fun getBookingById(bookingId: String): Result<Booking> {
        return try {
            val doc = firestore.collection("bookings")
                .document(bookingId)
                .get()
                .await()

            val booking = doc.toObject(Booking::class.java)
                ?: return Result.Error("Réservation introuvable")

            Result.Success(booking)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération de la réservation",
                exception = e
            )
        }
    }

    /**
     * Récupérer toutes les réservations d'un utilisateur
     */
    suspend fun getUserBookings(userId: String): Result<List<Booking>> {
        return try {
            val snapshot = firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val bookings = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Booking::class.java)
            }

            Result.Success(bookings)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération des réservations",
                exception = e
            )
        }
    }

    /**
     * Récupérer les réservations par statut
     */
    suspend fun getUserBookingsByStatus(
        userId: String,
        status: BookingStatus
    ): Result<List<Booking>> {
        return try {
            val snapshot = firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .whereEqualTo("status", status.displayName)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val bookings = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Booking::class.java)
            }

            Result.Success(bookings)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération des réservations",
                exception = e
            )
        }
    }

    /**
     * Mettre à jour une réservation
     */
    suspend fun updateBooking(booking: Booking): Result<Unit> {
        return try {
            firestore.collection("bookings")
                .document(booking.bookingId)
                .set(booking)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la mise à jour de la réservation",
                exception = e
            )
        }
    }

    /**
     * Annuler une réservation
     */
    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        return try {
            firestore.collection("bookings")
                .document(bookingId)
                .update("status", BookingStatus.ANNULEE.displayName)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de l'annulation de la réservation",
                exception = e
            )
        }
    }

    /**
     * Mettre à jour le statut d'une réservation
     */
    suspend fun updateBookingStatus(
        bookingId: String,
        status: BookingStatus
    ): Result<Unit> {
        return try {
            firestore.collection("bookings")
                .document(bookingId)
                .update("status", status.displayName)
                .await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la mise à jour du statut",
                exception = e
            )
        }
    }

    /**
     * Observer les changements sur les réservations d'un utilisateur
     */
    fun observeUserBookings(userId: String): Flow<Result<List<Booking>>> = callbackFlow {
        val listener = firestore.collection("bookings")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error("Erreur lors de l'écoute des réservations", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val bookings = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Booking::class.java)
                    }
                    trySend(Result.Success(bookings))
                }
            }

        awaitClose { listener.remove() }
    }

    /**
     * Vérifier la disponibilité d'un véhicule pour une période donnée
     */
    suspend fun checkVehicleAvailability(
        vehicleId: String,
        startDate: Timestamp,
        endDate: Timestamp
    ): Result<Boolean> {
        return try {
            val snapshot = firestore.collection("bookings")
                .whereEqualTo("vehicleId", vehicleId)
                .whereIn("status", listOf(
                    BookingStatus.EN_ATTENTE.displayName,
                    BookingStatus.CONFIRMEE.displayName,
                    BookingStatus.EN_COURS.displayName
                ))
                .get()
                .await()

            val overlappingBookings = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Booking::class.java)
            }.filter { booking ->
                // Vérifier s'il y a chevauchement de dates
                val bookingStart = booking.startDate.toDate().time
                val bookingEnd = booking.endDate.toDate().time
                val requestStart = startDate.toDate().time
                val requestEnd = endDate.toDate().time

                !(requestEnd <= bookingStart || requestStart >= bookingEnd)
            }

            Result.Success(overlappingBookings.isEmpty())
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la vérification de disponibilité",
                exception = e
            )
        }
    }
}

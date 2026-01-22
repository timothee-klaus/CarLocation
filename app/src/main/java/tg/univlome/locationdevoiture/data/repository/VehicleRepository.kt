package tg.univlome.locationdevoiture.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import tg.univlome.locationdevoiture.data.model.Vehicle
import tg.univlome.locationdevoiture.data.model.VehicleCategory
import tg.univlome.locationdevoiture.domain.util.Result

/**
 * Repository pour la gestion des véhicules
 */
class VehicleRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /**
     * Récupérer tous les véhicules disponibles
     */
    suspend fun getAvailableVehicles(): Result<List<Vehicle>> {
        return try {
            val snapshot = firestore.collection("vehicles")
                .whereEqualTo("isAvailable", true)
                .orderBy("pricePerDay", Query.Direction.ASCENDING)
                .get()
                .await()

            val vehicles = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Vehicle::class.java)
            }

            Result.Success(vehicles)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération des véhicules",
                exception = e
            )
        }
    }

    /**
     * Récupérer un véhicule par son ID
     */
    suspend fun getVehicleById(vehicleId: String): Result<Vehicle> {
        return try {
            val doc = firestore.collection("vehicles")
                .document(vehicleId)
                .get()
                .await()

            val vehicle = doc.toObject(Vehicle::class.java)
                ?: return Result.Error("Véhicule introuvable")

            Result.Success(vehicle)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération du véhicule",
                exception = e
            )
        }
    }

    /**
     * Récupérer les véhicules par catégorie
     */
    suspend fun getVehiclesByCategory(category: VehicleCategory): Result<List<Vehicle>> {
        return try {
            val snapshot = firestore.collection("vehicles")
                .whereEqualTo("isAvailable", true)
                .whereEqualTo("category", category.displayName)
                .orderBy("pricePerDay", Query.Direction.ASCENDING)
                .get()
                .await()

            val vehicles = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Vehicle::class.java)
            }

            Result.Success(vehicles)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la récupération des véhicules",
                exception = e
            )
        }
    }

    /**
     * Filtrer les véhicules selon plusieurs critères
     */
    suspend fun filterVehicles(
        category: VehicleCategory? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        transmission: String? = null,
        fuelTypes: List<String> = emptyList()
    ): Result<List<Vehicle>> {
        return try {
            var query: Query = firestore.collection("vehicles")
                .whereEqualTo("isAvailable", true)

            // Filtre par catégorie
            if (category != null) {
                query = query.whereEqualTo("category", category.displayName)
            }

            // Filtre par prix minimum
            if (minPrice != null) {
                query = query.whereGreaterThanOrEqualTo("pricePerDay", minPrice)
            }

            // Filtre par prix maximum
            if (maxPrice != null) {
                query = query.whereLessThanOrEqualTo("pricePerDay", maxPrice)
            }

            val snapshot = query.get().await()

            var vehicles = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Vehicle::class.java)
            }

            // Filtres additionnels en mémoire
            if (transmission != null) {
                vehicles = vehicles.filter { it.transmission.displayName == transmission }
            }

            if (fuelTypes.isNotEmpty()) {
                vehicles = vehicles.filter { vehicle ->
                    fuelTypes.contains(vehicle.fuelType.displayName)
                }
            }

            Result.Success(vehicles)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors du filtrage des véhicules",
                exception = e
            )
        }
    }

    /**
     * Rechercher des véhicules par texte
     */
    suspend fun searchVehicles(query: String): Result<List<Vehicle>> {
        return try {
            val snapshot = firestore.collection("vehicles")
                .whereEqualTo("isAvailable", true)
                .get()
                .await()

            val vehicles = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Vehicle::class.java)
            }.filter { vehicle ->
                vehicle.brand.contains(query, ignoreCase = true) ||
                vehicle.model.contains(query, ignoreCase = true) ||
                vehicle.category.displayName.contains(query, ignoreCase = true)
            }

            Result.Success(vehicles)
        } catch (e: Exception) {
            Result.Error(
                message = "Erreur lors de la recherche",
                exception = e
            )
        }
    }

    /**
     * Observer les changements sur les véhicules en temps réel
     */
    fun observeAvailableVehicles(): Flow<Result<List<Vehicle>>> = callbackFlow {
        val listener = firestore.collection("vehicles")
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error("Erreur lors de l'écoute des véhicules", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val vehicles = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Vehicle::class.java)
                    }
                    trySend(Result.Success(vehicles))
                }
            }

        awaitClose { listener.remove() }
    }
}

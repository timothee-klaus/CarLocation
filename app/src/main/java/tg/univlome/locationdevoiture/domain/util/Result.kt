package tg.univlome.locationdevoiture.domain.util

/**
 * Classe générique pour encapsuler le résultat d'une opération
 * avec succès, erreur ou état de chargement
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val exception: Exception? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()

    /**
     * Retourne les données si le résultat est un succès, null sinon
     */
    fun getOrNull(): T? = if (this is Success) data else null

    /**
     * Retourne les données si le résultat est un succès, sinon lance une exception
     */
    fun getOrThrow(): T {
        return when (this) {
            is Success -> data
            is Error -> throw exception ?: Exception(message)
            is Loading -> throw IllegalStateException("Result is still loading")
        }
    }

    /**
     * Applique une transformation si le résultat est un succès
     */
    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> Error(message, exception)
            is Loading -> Loading
        }
    }

    /**
     * Exécute une action si le résultat est un succès
     */
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) {
            action(data)
        }
        return this
    }

    /**
     * Exécute une action si le résultat est une erreur
     */
    inline fun onError(action: (String) -> Unit): Result<T> {
        if (this is Error) {
            action(message)
        }
        return this
    }
}

package tg.univlome.locationdevoiture.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import tg.univlome.locationdevoiture.data.model.Booking
import tg.univlome.locationdevoiture.data.model.BookingStatus
import tg.univlome.locationdevoiture.data.model.Vehicle
import tg.univlome.locationdevoiture.ui.theme.*

/**
 * Carte pour afficher une réservation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCard(
    booking: Booking,
    vehicle: Vehicle?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Image du véhicule
            if (vehicle != null) {
                AsyncImage(
                    model = vehicle.getMainImage(),
                    contentDescription = vehicle.getDisplayName(),
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Informations de la réservation
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Numéro de réservation
                Text(
                    text = booking.getBookingNumber(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Nom du véhicule
                if (vehicle != null) {
                    Text(
                        text = vehicle.getDisplayName(),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Dates
                Text(
                    text = booking.getFormattedDateRange(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge de statut
                    StatusBadge(status = booking.status)

                    // Prix
                    Text(
                        text = booking.getTotalPriceFormatted(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Secondary
                    )
                }
            }
        }
    }
}

/**
 * Badge de statut de réservation
 */
@Composable
fun StatusBadge(
    status: BookingStatus,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (status) {
        BookingStatus.EN_ATTENTE -> StatusPending
        BookingStatus.CONFIRMEE -> StatusConfirmed
        BookingStatus.EN_COURS -> StatusInProgress
        BookingStatus.TERMINEE -> StatusCompleted
        BookingStatus.ANNULEE -> StatusCancelled
    }

    val textColor = when (status) {
        BookingStatus.TERMINEE -> Color.White
        else -> Color.Black
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

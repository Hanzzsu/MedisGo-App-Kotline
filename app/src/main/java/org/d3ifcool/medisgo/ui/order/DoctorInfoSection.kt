package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor


@Composable
internal fun DoctorInfoSection(
    order: OrderDTO,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Doctor Profile Picture
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(20.dp)),
                model = order.doctor?.photoUrl.toString(),
                contentDescription = "Doctor's Profile Photo",
                placeholder = painterResource(R.drawable.profilephoto),
                error = painterResource(R.drawable.profilephoto),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Doctor Info
        Column(
            modifier = Modifier.weight(1f)
        ) {
            AppText.Large24(
                text = order.doctor?.name ?: "Nama Dokter",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AppMediumLightBlueColor.copy(alpha = 0.1f)
            ) {
                AppText.Semi20(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    text = order.doctor?.employeeData?.type ?: "Spesialis",
                    color = AppMediumLightBlueColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

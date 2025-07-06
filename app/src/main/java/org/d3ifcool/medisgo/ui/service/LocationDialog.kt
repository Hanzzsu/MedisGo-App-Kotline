package org.d3ifcool.medisgo.ui.service

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abidzakly.essentials.geolocation.AddressResult
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue2Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun LocationDialog(
    addressResult: AddressResult?,
    lastUpdatedTime: Date,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = AppDarkBlue2Color,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lokasi Saat Ini",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppDarkBlue2Color
                )
            }
        },
        text = {
            Column {
                // Status Badge
                Surface(
                    color = AppDarkBlue2Color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.wrapContentWidth()
                ) {
                    Text(
                        text = "LAST-LOCATION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppDarkBlue2Color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Koordinat Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFF8F9FA),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    // Address
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Alamat",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult?.displayName ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = AppDarkBlue2Color.copy(alpha = 0.1f)
                    )

                    // Latitude
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Latitude",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult?.latitude?.toString() ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = AppDarkBlue2Color.copy(alpha = 0.1f)
                    )

                    // Longitude
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Longitude",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult?.longitude?.toString() ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Timestamp
                Text(
                    text = "Terakhir diperbarui: ${
                        SimpleDateFormat(
                            "HH:mm:ss",
                            Locale.getDefault()
                        ).format(lastUpdatedTime)
                    }",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = AppDarkBlue2Color.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Tutup",
                    color = AppDarkBlue2Color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}
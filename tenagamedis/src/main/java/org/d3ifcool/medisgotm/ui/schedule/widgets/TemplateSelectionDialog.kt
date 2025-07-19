package org.d3ifcool.medisgotm.ui.schedule.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgosh.model.ScheduleTemplate
import org.d3ifcool.medisgosh.ui.theme.AppBackgroundWhite
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgotm.R
import org.d3ifcool.medisgotm.ui.profile.ProfileViewModel

@Composable
internal fun TemplateSelectionDialog(
    onDismissRequest: () -> Unit,
    onTemplateSelected: (ScheduleTemplate) -> Unit,
    onSaveAsTemplate: () -> Unit,
    onUpdateTemplate: (ScheduleTemplate) -> Unit,
    onDeleteTemplate: (ScheduleTemplate) -> Unit,
    viewModel: ProfileViewModel
) {
    val customTemplates by viewModel.customTemplates
    val allTemplates = ScheduleTemplate.getDefaultTemplates() + customTemplates

    AlertDialog(
        containerColor = AppBackgroundWhite,
        onDismissRequest = onDismissRequest,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Template Jadwal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor
                )
                TextButton(
                    onClick = onSaveAsTemplate
                ) {
                    Icon(
                        painter = painterResource(R.drawable.rounded_add),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = AppDarkBlueColor,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Tambah",
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column {
                Text(
                    text = "Pilih template jadwal yang sesuai dengan kebutuhan Anda:",
                    fontSize = 14.sp,
                    color = AppDarkBlueColor.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allTemplates) { template ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTemplateSelected(template) },
                            colors = CardDefaults.cardColors(
                                containerColor = AppDarkBlueColor.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = template.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AppDarkBlueColor
                                        )
                                        if (template.isCustom) {
                                            Spacer(Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = AppDarkToscaColor.copy(alpha = 0.2f),
                                                        shape = RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Kustom",
                                                    fontSize = 10.sp,
                                                    color = AppDarkToscaColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = template.description,
                                        fontSize = 12.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.7f)
                                    )
                                }

                                if (template.isCustom) {
                                    Row {
                                        IconButton(
                                            onClick = { onUpdateTemplate(template) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Update template",
                                                tint = AppDarkBlueColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        IconButton(
                                            onClick = { onDeleteTemplate(template) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete template",
                                                tint = AppDanger,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(
                    text = "Tutup",
                    color = AppDarkBlueColor,
                    fontSize = 15.sp,
                )
            }
        }
    )
}

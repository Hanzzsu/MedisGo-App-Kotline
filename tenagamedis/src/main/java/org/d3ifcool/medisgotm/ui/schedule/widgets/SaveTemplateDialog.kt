package org.d3ifcool.medisgotm.ui.schedule.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgosh.ui.theme.AppBackgroundWhite
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor

@Composable
internal fun SaveTemplateDialog(
    templateName: String,
    templateDescription: String,
    onTemplateNameChange: (String) -> Unit,
    onTemplateDescriptionChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
    onSaveTemplate: () -> Unit
) {
    AlertDialog(
        containerColor = AppBackgroundWhite,
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Simpan Template",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppDarkBlueColor
            )
        },
        text = {
            Column {
                Text(
                    text = "Simpan jadwal saat ini sebagai template untuk digunakan nanti.",
                    fontSize = 14.sp,
                    color = AppDarkBlueColor.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = templateName,
                    onValueChange = onTemplateNameChange,
                    label = { Text("Nama Template") },
                    placeholder = { Text("Shift Pagi", fontSize = 14.sp) },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Text,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        focusedBorderColor = AppDarkBlueColor,
                        cursorColor = AppDarkBlueColor,
                        selectionColors = TextSelectionColors(
                            handleColor = AppDarkBlueColor,
                            backgroundColor = AppDarkBlueColor.copy(alpha = 0.4f)
                        )
                    ),
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = templateDescription,
                    onValueChange = onTemplateDescriptionChange,
                    label = { Text("Deskripsi (Opsional)") },
                    placeholder = { Text("Jadwal kerja shift pagi 07:00-15:00", fontSize = 14.sp) },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        focusedBorderColor = AppDarkBlueColor,
                        cursorColor = AppDarkBlueColor,
                        selectionColors = TextSelectionColors(
                            handleColor = AppDarkBlueColor,
                            backgroundColor = AppDarkBlueColor.copy(alpha = 0.4f)
                        )
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveTemplate,
                enabled = templateName.isNotBlank()
            ) {
                Text(
                    text = "Simpan",
                    color = if (templateName.isNotBlank()) AppDarkBlueColor else AppDarkBlueColor.copy(
                        alpha = 0.5f
                    ),
                    fontSize = 15.sp
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(
                    text = "Batal",
                    color = AppDanger,
                    fontSize = 15.sp,
                )
            }
        }
    )
}

package org.d3ifcool.medisgosh.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.Timestamp
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppBrightRed
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppGray2Color
import org.d3ifcool.medisgosh.ui.theme.AppGrayColor
import org.d3ifcool.medisgosh.ui.theme.AppLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppTypography
import org.d3ifcool.medisgosh.util.AppHelper

class AppInput {
    companion object {
        // Optimized shared composable for labels
        @Composable
        private fun InputLabel(
            label: String,
            isRequired: Boolean = false
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppDarkBlueColor,
                        letterSpacing = 0.1.sp
                    )
                )
                if (isRequired) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "*",
                        color = AppBrightRed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Optimized shared composable for styled text fields
        @Composable
        private fun StyledTextField(
            modifier: Modifier = Modifier,
            isPassword: Boolean = false,
            isEmail: Boolean = false,
            isTextOnly: Boolean = false,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = Color.Black,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
            keyboardType: KeyboardType = KeyboardType.Text,
            keyboardActions: KeyboardActions = KeyboardActions.Default,
            imeAction: ImeAction = ImeAction.Default,
            shape: Shape? = null,
            isError: Boolean = false,
            enabled: Boolean = true,
            readOnly: Boolean = false,
            testTag: String,
            prefix: @Composable() (() -> Unit)? = null,
            suffix: @Composable() (() -> Unit)? = null,
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            customKeyboardType: KeyboardType? = null,
            onValueChange: (String) -> Unit,
            onValueChangeFilter: ((String) -> String)? = null,
            singleLine: Boolean = true,
        ) {
            var passwordVisible by rememberSaveable { mutableStateOf(false) }
            var isFocused by remember { mutableStateOf(false) }

            Card(
                modifier = modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (isFocused) 4.dp else 2.dp
                ),
                border = BorderStroke(
                    width = if (isError) 2.dp else if (isFocused) 2.dp else 1.dp,
                    color = when {
                        isError -> AppBrightRed
                        isFocused -> AppBlueColor
                        else -> AppGray2Color.copy(alpha = 0.3f)
                    }
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White,
                ),
            ) {
                TextField(
                    singleLine = singleLine,
                    prefix = prefix,
                    suffix = suffix,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                        },
                    shape = RoundedCornerShape(12.dp),
                    enabled = enabled,
                    readOnly = readOnly,
                    isError = false, // Handle error state through card styling
                    textStyle = AppTypography.copy(
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        color = fontColor,
                        letterSpacing = 0.2.sp
                    ),
                    value = value,
                    onValueChange = { newValue ->
                        val filteredValue = when {
                            isTextOnly -> {
                                // Filter to allow only letters and spaces
                                newValue.filter { char -> char.isLetter() || char.isWhitespace() }
                            }

                            onValueChangeFilter != null -> onValueChangeFilter.invoke(newValue)
                            else -> newValue
                        }
                        onValueChange(filteredValue)
                    },
                    placeholder = {
                        Text(
                            text = placeHolder,
                            style = TextStyle(
                                fontSize = fontSize,
                                fontWeight = FontWeight.Normal,
                                color = placeHolderColor ?: AppGray2Color,
                                letterSpacing = 0.1.sp
                            )
                        )
                    },
                    colors = colors ?: TextFieldDefaults.colors(
                        unfocusedTextColor = fontColor,
                        focusedTextColor = fontColor,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        errorContainerColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                        cursorColor = AppBlueColor,
                        selectionColors = TextSelectionColors(
                            handleColor = AppBlueColor,
                            backgroundColor = AppBlueColor.copy(alpha = 0.4f)
                        )
                    ),
                    visualTransformation = if (passwordVisible || !isPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = if (isPassword || isEmail) KeyboardCapitalization.None else capitalization,
                        keyboardType = customKeyboardType
                            ?: (if (isPassword) KeyboardType.Password else if (isEmail) KeyboardType.Email else keyboardType),
                        imeAction = imeAction
                    ),
                    keyboardActions = keyboardActions,
                    leadingIcon = leadingIcon,
                    trailingIcon = if (isPassword) {
                        {
                            val image = if (passwordVisible)
                                Icons.Filled.Visibility
                            else
                                Icons.Filled.VisibilityOff

                            val description = stringResource(
                                if (passwordVisible) R.string.hide_password else R.string.show_password
                            )

                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = image,
                                    contentDescription = description,
                                    tint = AppBlueColor
                                )
                            }
                        }
                    } else if (trailingIcon != null) {
                        { trailingIcon() }
                    } else null,
                )
            }

            // Error Message
            if (isError) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Please enter a valid value",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = AppBrightRed
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        @Composable
        fun Default(
            modifier: Modifier = Modifier,
            isEmail: Boolean = false,
            isPassword: Boolean = false,
            isTextOnly: Boolean = false,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = Color.Black,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
            keyboardType: KeyboardType = KeyboardType.Text,
            keyboardActions: KeyboardActions = KeyboardActions.Default,
            imeAction: ImeAction = ImeAction.Default,
            shape: Shape? = null,
            isError: Boolean = false,
            enabled: Boolean = true,
            readOnly: Boolean = false,
            singleLine: Boolean = true,
            testTag: String,
            prefix: @Composable() (() -> Unit)? = null,
            suffix: @Composable() (() -> Unit)? = null,
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            onValueChange: (String) -> Unit
        ) {
            StyledTextField(
                modifier = modifier,
                isPassword = isPassword,
                isEmail = isEmail,
                isTextOnly = isTextOnly,
                value = value,
                placeHolder = placeHolder,
                fontSize = fontSize,
                fontWeight = fontWeight,
                fontColor = fontColor,
                placeHolderColor = placeHolderColor,
                placeHolderStyle = placeHolderStyle,
                containerColor = containerColor,
                colors = colors,
                capitalization = capitalization,
                keyboardType = keyboardType,
                keyboardActions = keyboardActions,
                imeAction = imeAction,
                shape = shape,
                isError = isError,
                enabled = enabled,
                readOnly = readOnly,
                testTag = testTag,
                prefix = prefix,
                suffix = suffix,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                onValueChange = onValueChange,
                singleLine = singleLine,
            )
        }

        @Composable
        fun WithLabel(
            label: String,
            paddingGap: Dp = 16.dp,
            modifier: Modifier = Modifier,
            isPassword: Boolean = false,
            isTextOnly: Boolean = false,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = Color.Black,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
            keyboardType: KeyboardType = KeyboardType.Text,
            keyboardActions: KeyboardActions = KeyboardActions.Default,
            imeAction: ImeAction = ImeAction.Default,
            shape: Shape? = null,
            isError: Boolean = false,
            isRequired: Boolean = false,
            enabled: Boolean = true,
            readOnly: Boolean = false,
            singleLine: Boolean = true,
            testTag: String = "",
            prefix: @Composable() (() -> Unit)? = null,
            suffix: @Composable() (() -> Unit)? = null,
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            onValueChange: (String) -> Unit
        ) {
            Column {
                if (label.isNotEmpty()) {
                    InputLabel(label = label, isRequired = isRequired)
                }

                StyledTextField(
                    modifier = modifier,
                    isPassword = isPassword,
                    isTextOnly = isTextOnly,
                    value = value,
                    placeHolder = placeHolder,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontColor = fontColor,
                    placeHolderColor = placeHolderColor,
                    placeHolderStyle = placeHolderStyle,
                    containerColor = containerColor,
                    colors = colors,
                    capitalization = capitalization,
                    keyboardType = keyboardType,
                    keyboardActions = keyboardActions,
                    imeAction = imeAction,
                    shape = shape,
                    isError = isError,
                    enabled = enabled,
                    readOnly = readOnly,
                    testTag = testTag,
                    prefix = prefix,
                    suffix = suffix,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                )

                Spacer(Modifier.height(paddingGap))
            }
        }

        @Composable
        fun DatePicker(
            useLabel: Boolean = false,
            label: String = "",
            paddingGap: Dp = 16.dp,
            modifier: Modifier = Modifier,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = AppDarkBlueColor,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            shape: Shape? = null,
            isError: Boolean = false,
            isRequired: Boolean = false,
            readOnly: Boolean = false,
            testTag: String,
            onValueChange: (String) -> Unit
        ) {
            var showDatePicker by remember { mutableStateOf(false) }
            var isFocused by remember { mutableStateOf(false) }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    onDateSelected = { date ->
                        onValueChange(date.toString())
                        showDatePicker = false
                    }
                )
            }

            Column(
                modifier = modifier
            ) {
                if (useLabel && label.isNotEmpty()) {
                    InputLabel(label = label, isRequired = isRequired)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            showDatePicker = true
                        },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isFocused) 4.dp else 2.dp
                    ),
                    border = BorderStroke(
                        width = if (isError) 2.dp else if (isFocused) 2.dp else 1.dp,
                        color = when {
                            isError -> AppBrightRed
                            isFocused -> AppBlueColor
                            else -> AppGray2Color.copy(alpha = 0.3f)
                        }
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isError -> AppBrightRed.copy(alpha = 0.05f)
                            isFocused -> AppLightBlueColor.copy(alpha = 0.1f)
                            else -> containerColor ?: Color.White
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag(testTag),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isNotEmpty()) {
                                Text(
                                    text = value,
                                    style = TextStyle(
                                        fontSize = fontSize,
                                        fontWeight = fontWeight,
                                        color = fontColor,
                                        letterSpacing = 0.2.sp
                                    )
                                )
                            } else {
                                Text(
                                    text = placeHolder,
                                    style = TextStyle(
                                        fontSize = fontSize,
                                        fontWeight = FontWeight.Normal,
                                        color = placeHolderColor ?: AppGray2Color,
                                        letterSpacing = 0.1.sp
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            AppBlueColor.copy(alpha = 0.1f),
                                            AppLightBlueColor.copy(alpha = 0.2f)
                                        )
                                    )
                                )
                                .clickable {
                                    showDatePicker = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.calendar),
                                contentDescription = "Pick Date Button",
                                tint = AppBlueColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Please select a valid date",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = AppBrightRed
                        ),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(Modifier.height(paddingGap))
            }
        }

        @Composable
        fun <T> Dropdown(
            label: String? = null,
            paddingGap: Dp = 16.dp,
            testTag: String = "",
            isRequired: Boolean = false,
            dropdownItems: List<T>,
            modifier: Modifier = Modifier,
            initialValue: T,
            placeHolder: String,
            leadingIcon: @Composable() (() -> Unit)? = null,
            onItemSelected: (T) -> Unit
        ) {
            var expanded by remember { mutableStateOf(false) }
            var isFocused by remember { mutableStateOf(false) }

            Box(modifier = modifier) {
                Column {
                    if (label != null) {
                        InputLabel(label = label, isRequired = isRequired)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable { expanded = true },
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (expanded) 4.dp else 2.dp
                        ),
                        border = BorderStroke(
                            width = if (expanded) 2.dp else 1.dp,
                            color = if (expanded) AppBlueColor else AppGray2Color.copy(alpha = 0.3f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag(testTag),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Leading Icon
                                leadingIcon?.let {
                                    it()
                                    Spacer(modifier = Modifier.width(12.dp))
                                }

                                // Text Content
                                Text(
                                    text = initialValue?.toString() ?: placeHolder,
                                    style = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = if (initialValue?.toString().isNullOrEmpty()
                                        ) AppGray2Color else Color.Black,
                                        letterSpacing = 0.1.sp
                                    ),
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 1,
                                )
                            }

                            // Trailing Icon (Arrow)
                            Icon(
                                painter = painterResource(
                                    if (expanded) R.drawable.baseline_keyboard_arrow_up_24
                                    else R.drawable.baseline_keyboard_arrow_down_24
                                ),
                                contentDescription = "Dropdown Button",
                                tint = AppBlueColor
                            )
                        }
                    }

                    Spacer(Modifier.height(paddingGap))
                }

                DropdownMenu(
                    containerColor = Color.White,
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    dropdownItems.forEach { item ->
                        val isSelected = item == initialValue
                        DropdownMenuItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) AppBlueColor else Color.Transparent),
                            text = { AppText.Small15(text = item.toString()) },
                            onClick = {
                                onItemSelected(item)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        @Composable
        fun IsDigitOnly(
            label: String = "",
            paddingGap: Dp = 16.dp,
            modifier: Modifier = Modifier,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = Color.Black,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            keyboardActions: KeyboardActions = KeyboardActions.Default,
            imeAction: ImeAction = ImeAction.Next,
            shape: Shape? = null,
            isError: Boolean = false,
            isRequired: Boolean = false,
            enabled: Boolean = true,
            readOnly: Boolean = false,
            singleLine: Boolean = true,
            testTag: String = "",
            prefix: @Composable() (() -> Unit)? = null,
            suffix: @Composable() (() -> Unit)? = null,
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            onValueChange: (String) -> Unit
        ) {
            Column {
                if (label.isNotEmpty()) {
                    InputLabel(label = label, isRequired = isRequired)
                }

                StyledTextField(
                    modifier = modifier,
                    value = value,
                    placeHolder = placeHolder,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontColor = fontColor,
                    placeHolderColor = placeHolderColor,
                    placeHolderStyle = placeHolderStyle,
                    containerColor = containerColor,
                    colors = colors,
                    keyboardActions = keyboardActions,
                    imeAction = imeAction,
                    shape = shape,
                    isError = isError,
                    enabled = enabled,
                    readOnly = readOnly,
                    testTag = testTag,
                    prefix = prefix,
                    suffix = suffix,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    customKeyboardType = KeyboardType.Number,
                    onValueChange = onValueChange,
                    onValueChangeFilter = { newValue ->
                        if (newValue.all { char -> char.isDigit() }) newValue else value
                    },
                    singleLine = singleLine,
                )

                Spacer(Modifier.height(paddingGap))
            }
        }

        @Composable
        fun IsTextOnly(
            label: String = "",
            paddingGap: Dp = 16.dp,
            modifier: Modifier = Modifier,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = Color.Black,
            placeHolderColor: Color? = null,
            placeHolderStyle: TextStyle? = null,
            containerColor: Color? = null,
            colors: TextFieldColors? = null,
            capitalization: KeyboardCapitalization = KeyboardCapitalization.Words,
            keyboardActions: KeyboardActions = KeyboardActions.Default,
            imeAction: ImeAction = ImeAction.Next,
            shape: Shape? = null,
            isError: Boolean = false,
            isRequired: Boolean = false,
            enabled: Boolean = true,
            readOnly: Boolean = false,
            singleLine: Boolean = true,
            testTag: String = "",
            prefix: @Composable() (() -> Unit)? = null,
            suffix: @Composable() (() -> Unit)? = null,
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            onValueChange: (String) -> Unit
        ) {
            Column {
                if (label.isNotEmpty()) {
                    InputLabel(label = label, isRequired = isRequired)
                }

                StyledTextField(
                    modifier = modifier,
                    isTextOnly = true,
                    value = value,
                    placeHolder = placeHolder,
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontColor = fontColor,
                    placeHolderColor = placeHolderColor,
                    placeHolderStyle = placeHolderStyle,
                    containerColor = containerColor,
                    colors = colors,
                    capitalization = capitalization,
                    keyboardActions = keyboardActions,
                    imeAction = imeAction,
                    shape = shape,
                    isError = isError,
                    enabled = enabled,
                    readOnly = readOnly,
                    testTag = testTag,
                    prefix = prefix,
                    suffix = suffix,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                )

                Spacer(Modifier.height(paddingGap))
            }
        }

        @Composable
        fun DateRangePickerDialog(
            onDismissRequest: () -> Unit,
            initialStartDate: Timestamp? = null,
            initialEndDate: Timestamp? = null,
            onDateRangeSelected: (Timestamp, Timestamp) -> Unit
        ) {
            var startDate by remember { mutableStateOf(initialStartDate) }
            var endDate by remember { mutableStateOf(initialEndDate) }
            var showStartDatePicker by remember { mutableStateOf(false) }
            var showEndDatePicker by remember { mutableStateOf(false) }

            Dialog(onDismissRequest = onDismissRequest) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppText.Large24(
                                text = "Pilih Rentang Tanggal",
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = onDismissRequest,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        Color.Gray.copy(alpha = 0.1f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.Gray
                                )
                            }
                        }

                        // Start Date Picker
                        Column {
                            AppText.Small15(
                                text = "Tanggal Mulai",
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(8.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clickable { showStartDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AppGray2Color.copy(alpha = 0.3f)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppText.Small15(
                                        text = startDate?.let { AppHelper.dateFormat(it) }
                                            ?: "Pilih tanggal mulai",
                                        color = if (startDate != null) Color.Black else AppGray2Color
                                    )
                                    Icon(
                                        painter = painterResource(R.drawable.calendar),
                                        contentDescription = "Calendar",
                                        tint = AppBlueColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // End Date Picker
                        Column {
                            AppText.Small15(
                                text = "Tanggal Akhir",
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(8.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clickable { showEndDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AppGray2Color.copy(alpha = 0.3f)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppText.Small15(
                                        text = endDate?.let { AppHelper.dateFormat(it) }
                                            ?: "Pilih tanggal akhir",
                                        color = if (endDate != null) Color.Black else AppGray2Color
                                    )
                                    Icon(
                                        painter = painterResource(R.drawable.calendar),
                                        contentDescription = "Calendar",
                                        tint = AppBlueColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismissRequest,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = AppDarkBlueColor
                                ),
                                border = BorderStroke(1.dp, AppDarkBlueColor)
                            ) {
                                AppText.Small14(
                                    text = "Batal",
                                    color = AppDarkBlueColor
                                )
                            }

                            Button(
                                onClick = {
                                    if (startDate != null && endDate != null) {
                                        onDateRangeSelected(startDate!!, endDate!!)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = startDate != null && endDate != null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppToscaColor,
                                    disabledContainerColor = AppGray2Color
                                )
                            ) {
                                AppText.Small14(
                                    text = "Terapkan",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Start Date Picker Dialog
            if (showStartDatePicker) {
                DatePickerDialog2(
                    startDate = startDate,
                    endDate = endDate,
                    isSelectingStartDate = true,
                    onDismissRequest = { showStartDatePicker = false },
                    onDateSelected = { date ->
                        startDate = date
                        showStartDatePicker = false
                    }
                )
            }

            // End Date Picker Dialog
            if (showEndDatePicker) {
                DatePickerDialog2(
                    startDate = startDate,
                    endDate = endDate,
                    isSelectingStartDate = false,
                    onDismissRequest = { showEndDatePicker = false },
                    onDateSelected = { date ->
                        endDate = date
                        showEndDatePicker = false
                    }
                )
            }
        }

        @Composable
        fun ClickableField(
            useLabel: Boolean = false,
            label: String = "",
            paddingGap: Dp = 16.dp,
            modifier: Modifier = Modifier,
            value: String,
            placeHolder: String = "",
            fontSize: TextUnit = 15.sp,
            fontWeight: FontWeight = FontWeight.Normal,
            fontColor: Color = AppDarkBlueColor,
            placeHolderColor: Color? = null,
            containerColor: Color? = null,
            isError: Boolean = false,
            isRequired: Boolean = false,
            enabled: Boolean = true,
            testTag: String = "",
            leadingIcon: @Composable() (() -> Unit)? = null,
            trailingIcon: @Composable() (() -> Unit)? = null,
            onClick: () -> Unit
        ) {
            var isFocused by remember { mutableStateOf(false) }
            var isPressed by remember { mutableStateOf(false) }

            Column(
                modifier = modifier
            ) {
                if (useLabel && label.isNotEmpty()) {
                    InputLabel(label = label, isRequired = isRequired)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (enabled) {
                                isPressed = true
                                onClick()
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = when {
                            isPressed -> 6.dp
                            isFocused -> 4.dp
                            else -> 2.dp
                        }
                    ),
                    border = BorderStroke(
                        width = if (isError) 2.dp else if (isFocused || isPressed) 2.dp else 1.dp,
                        color = when {
                            isError -> AppBrightRed
                            isFocused || isPressed -> AppBlueColor
                            else -> AppGray2Color.copy(alpha = 0.3f)
                        }
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            !enabled -> AppGray2Color.copy(alpha = 0.1f)
                            isError -> AppBrightRed.copy(alpha = 0.05f)
                            isFocused || isPressed -> AppLightBlueColor.copy(alpha = 0.1f)
                            else -> containerColor ?: Color.White
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag(testTag),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Leading Icon
                        leadingIcon?.let {
                            it()
                            Spacer(modifier = Modifier.width(12.dp))
                        }

                        // Content
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isNotEmpty()) {
                                Text(
                                    text = value,
                                    style = TextStyle(
                                        fontSize = fontSize,
                                        fontWeight = fontWeight,
                                        color = if (enabled) fontColor else fontColor.copy(alpha = 0.5f),
                                        letterSpacing = 0.2.sp
                                    )
                                )
                            } else {
                                Text(
                                    text = placeHolder,
                                    style = TextStyle(
                                        fontSize = fontSize,
                                        fontWeight = FontWeight.Normal,
                                        color = if (enabled) (placeHolderColor
                                            ?: AppGray2Color) else (placeHolderColor
                                            ?: AppGray2Color).copy(alpha = 0.5f),
                                        letterSpacing = 0.1.sp
                                    )
                                )
                            }
                        }

                        // Trailing Icon
                        trailingIcon?.let {
                            Spacer(modifier = Modifier.width(12.dp))
                            it()
                        }
                    }
                }

                // Error Message
                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Please select a valid option",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = AppBrightRed
                        ),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(Modifier.height(paddingGap))
            }

            // Reset pressed state after a short delay
            LaunchedEffect(isPressed) {
                if (isPressed) {
                    kotlinx.coroutines.delay(100)
                    isPressed = false
                }
            }
        }
    }
}
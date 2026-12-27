package com.arabiyyah.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arabiyyah.app.ui.theme.ArabicFontOption
import com.arabiyyah.app.ui.theme.EmeraldDark
import com.arabiyyah.app.ui.theme.EmeraldPrimary
import com.arabiyyah.app.ui.theme.GoldAccent
import com.arabiyyah.app.ui.theme.LocalArabicFontOption
import com.arabiyyah.app.ui.theme.LocalArabicFontSizeSp
import com.arabiyyah.app.ui.theme.LocalSetArabicFontOption
import com.arabiyyah.app.ui.theme.LocalSetArabicFontSize
import com.arabiyyah.app.ui.theme.LocalThemeIsDark
import com.arabiyyah.app.ui.theme.ThemePreferences
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FontSettingsDialog(
    onDismiss: () -> Unit
) {
    val currentSize = LocalArabicFontSizeSp.current
    val currentOption = LocalArabicFontOption.current
    val setFontSize = LocalSetArabicFontSize.current
    val setFontOption = LocalSetArabicFontOption.current
    val isDark = LocalThemeIsDark.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Настройка арабского шрифта",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Arabic preview
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFDF8EE),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "الْقِرَاءَةُ مِفْتَاحُ الْمَعْرِفَةِ",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            textAlign = TextAlign.Center,
                            fontFamily = currentOption.fontFamily,
                            fontSize = currentSize.sp,
                            lineHeight = (currentSize * 1.85f).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Size step controls + readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Размер текста:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { setFontSize(currentSize - 2f) },
                            enabled = currentSize > ThemePreferences.MIN_FONT_SIZE_SP,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("A−", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${currentSize.roundToInt()} sp",
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) GoldAccent else EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { setFontSize(currentSize + 2f) },
                            enabled = currentSize < ThemePreferences.MAX_FONT_SIZE_SP,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("A+", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Slider(
                    value = currentSize,
                    onValueChange = { setFontSize((it / 2f).roundToInt() * 2f) },
                    valueRange = ThemePreferences.MIN_FONT_SIZE_SP..ThemePreferences.MAX_FONT_SIZE_SP,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldAccent,
                        activeTrackColor = EmeraldPrimary
                    )
                )

                // Preset size chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "20" to 20f,
                        "24" to 24f,
                        "26" to 26f,
                        "30" to 30f,
                        "34" to 34f
                    ).forEach { (label, sizeVal) ->
                        val selected = currentSize.roundToInt() == sizeVal.roundToInt()
                        FilterChip(
                            selected = selected,
                            onClick = { setFontSize(sizeVal) },
                            label = {
                                Text(
                                    text = "$label sp",
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    text = "Начертание шрифта:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                // Font family picker
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArabicFontOption.entries.forEach { option ->
                        val isSelected = option == currentOption
                        Surface(
                            onClick = { setFontOption(option) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) GoldAccent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = option.displayName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.sampleLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "العربية",
                                    fontFamily = option.fontFamily,
                                    fontSize = 22.sp,
                                    color = if (isSelected) {
                                        if (isDark) GoldAccent else EmeraldPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                )
            ) {
                Text("Готово", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    setFontSize(ThemePreferences.DEFAULT_FONT_SIZE_SP)
                    setFontOption(ArabicFontOption.AMIRI)
                }
            ) {
                Text("Сбросить", color = if (isDark) GoldAccent else EmeraldDark)
            }
        }
    )
}

package com.arabiyyah.app.ui.screens

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.arabiyyah.app.data.JsonDataLoader
import com.arabiyyah.app.data.UnitData
import com.arabiyyah.app.ui.components.FontSettingsDialog
import com.arabiyyah.app.ui.theme.ArabicFontOption
import com.arabiyyah.app.ui.theme.ArabicTitleStyle
import com.arabiyyah.app.ui.theme.EmeraldPrimary
import com.arabiyyah.app.ui.theme.GoldAccent
import com.arabiyyah.app.ui.theme.LocalArabicFontOption
import com.arabiyyah.app.ui.theme.LocalArabicFontSizeSp
import com.arabiyyah.app.ui.theme.LocalThemeIsDark
import com.arabiyyah.app.ui.theme.LocalThemeToggle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarIrabScreen(
    initialUnitNum: Int = 1,
    initialTab: Int = 0,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var units by remember { mutableStateOf<List<UnitData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedUnitNum by remember { mutableIntStateOf(initialUnitNum.coerceIn(1, 8)) }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    val isDarkTheme = LocalThemeIsDark.current
    val onToggleTheme = LocalThemeToggle.current
    val arabicFontSizeSp = LocalArabicFontSizeSp.current
    val arabicFontOption = LocalArabicFontOption.current
    var showFontDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        units = JsonDataLoader.loadUnits(context)
        isLoading = false
    }

    val currentUnit = remember(units, selectedUnitNum) {
        units.find { it.unitNum == selectedUnitNum }
    }

    val blocks = remember(currentUnit, selectedTab) {
        if (selectedTab == 0) currentUnit?.grammarBlocks.orEmpty()
        else currentUnit?.irabBlocks.orEmpty()
    }

    val htmlContent = remember(blocks, isDarkTheme, selectedTab, selectedUnitNum, arabicFontSizeSp, arabicFontOption) {
        buildStyledHtmlDocument(blocks, isDarkTheme, selectedTab, arabicFontSizeSp, arabicFontOption)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedTab == 0) "القَوَاعِدُ النَّحْوِيَّةُ وَالصَّرْفُ" else "الإِعْرَابُ التَّفْصِيلِيُّ",
                            style = ArabicTitleStyle.copy(fontSize = 19.sp, color = Color.White)
                        )
                        Text(
                            text = if (selectedTab == 0) "Грамматика и морфология • Глава $selectedUnitNum"
                            else "Синтаксический разбор (и'раб) • Глава $selectedUnitNum",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldAccent
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showFontDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "Настройки шрифта",
                            tint = GoldAccent
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Светлая тема" else "Тёмная тема",
                            tint = GoldAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = EmeraldPrimary,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = GoldAccent
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "القواعد (${currentUnit?.grammarBlocks?.size ?: 0})",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 0) (if (isDarkTheme) GoldAccent else EmeraldPrimary) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "الإعراب (${currentUnit?.irabBlocks?.size ?: 0})",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == 1) (if (isDarkTheme) GoldAccent else EmeraldPrimary) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(units, key = { it.unitNum }) { unit ->
                        val isSelected = selectedUnitNum == unit.unitNum
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedUnitNum = unit.unitNum },
                            label = { Text("الوحدة ${unit.unitNum}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (blocks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Нет материалов в этом разделе для данной главы.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    GrammarWebViewContent(
                        html = htmlContent,
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    )
                }
            }
        }
        if (showFontDialog) {
            FontSettingsDialog(onDismiss = { showFontDialog = false })
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GrammarWebViewContent(
    html: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                settings.javaScriptEnabled = false
                settings.allowFileAccess = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = false
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("file:///android_res/", html, "text/html", "utf-8", null)
        }
    )
}

private fun buildStyledHtmlDocument(
    blocks: List<String>,
    isDark: Boolean,
    selectedTab: Int,
    arabicFontSizeSp: Float,
    arabicFontOption: ArabicFontOption
): String {
    val bg = if (isDark) "#0F172A" else "#F8FAFC"
    val cardBg = if (isDark) "#1E293B" else "#FFFFFF"
    val altBg = if (isDark) "#0B1220" else "#F1F5F9"
    val textMain = if (isDark) "#E2E8F0" else "#1E293B"
    val textMuted = if (isDark) "#94A3B8" else "#475569"
    val border = if (isDark) "#334155" else "#E2E8F0"
    val primary = if (isDark) "#34D399" else "#059669"
    val gold = if (isDark) "#FBBF24" else "#B45309"

    val arabicCssFont = when (arabicFontOption) {
        ArabicFontOption.AMIRI -> "'AmiriApp', serif"
        ArabicFontOption.SCHEHERAZADE -> "'ScheherazadeApp', serif"
        ArabicFontOption.SERIF -> "serif"
        ArabicFontOption.SANS -> "sans-serif"
    }
    val arabicFontPx = (arabicFontSizeSp * 0.78f).coerceIn(15f, 28f).toInt()
    val fontFaceCss = """
        @font-face {
          font-family: 'AmiriApp';
          src: url('file:///android_res/font/amiri_regular.ttf');
          font-weight: 400;
        }
        @font-face {
          font-family: 'AmiriApp';
          src: url('file:///android_res/font/amiri_bold.ttf');
          font-weight: 700;
        }
        @font-face {
          font-family: 'ScheherazadeApp';
          src: url('file:///android_res/font/scheherazade_new_regular.ttf');
          font-weight: 400;
        }
        @font-face {
          font-family: 'ScheherazadeApp';
          src: url('file:///android_res/font/scheherazade_new_bold.ttf');
          font-weight: 700;
        }
    """.trimIndent()

    val bodyContent = blocks.joinToString("\n<div class=\"spacer\"></div>\n")

    return """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            $fontFaceCss
            * { box-sizing: border-box; }
            body {
              margin: 0;
              padding: 10px 12px 28px 12px;
              background: $bg;
              color: $textMain;
              font-family: sans-serif;
              font-size: 15px;
              line-height: 1.65;
            }
            .spacer { height: 12px; }
            .grammar-card, .rule-box, .irab-card, .irab-box {
              background: $cardBg;
              border: 1px solid $border;
              border-radius: 14px;
              padding: 14px;
              margin-bottom: 12px;
              overflow-x: auto;
            }
            .grammar-card-title, .rule-box h3, .irab-phrase-ar {
              font-weight: 700;
              color: $primary;
              font-family: $arabicCssFont;
              font-size: ${arabicFontPx}px;
              margin: 0 0 10px 0;
            }
            .irab-phrase-ar, .ar, .arabic-text, .irab-target, .irab-word, .irab-desc-ar, .td-ar, .quran-ayah {
              direction: rtl;
              unicode-bidi: isolate;
              font-family: $arabicCssFont;
              font-size: ${arabicFontPx}px;
              line-height: 1.95;
            }
            .irab-phrase-header {
              background: $altBg;
              border-right: 4px solid $gold;
              padding: 10px 12px;
              border-radius: 10px;
              margin-bottom: 10px;
            }
            .irab-phrase-ru, .ru-translation, .irab-desc-ru, .td-ru {
              color: $textMuted;
              font-size: 14px;
              margin-top: 4px;
            }
            .theory-body { color: $textMain; }
            .theory-highlight {
              background: $altBg;
              border-left: 3px solid $primary;
              padding: 8px 10px;
              border-radius: 8px;
              margin-top: 8px;
            }
            ul, ol { padding-left: 18px; margin: 6px 0; }
            li { margin-bottom: 5px; }
            code {
              background: $altBg;
              color: $gold;
              padding: 1px 5px;
              border-radius: 5px;
              font-family: serif;
              font-size: 16px;
            }
            table, .data-table {
              width: 100%;
              border-collapse: collapse;
              margin-top: 10px;
              font-size: 13.5px;
              display: block;
              overflow-x: auto;
            }
            th, td {
              border: 1px solid $border;
              padding: 7px 8px;
              vertical-align: top;
              text-align: left;
            }
            th {
              background: $altBg;
              color: $primary;
              font-weight: 700;
            }
            .irab-row {
              border-bottom: 1px dashed $border;
              padding: 8px 0;
            }
            .irab-row:last-child { border-bottom: none; }
            .badge-tag, .tag {
              display: inline-block;
              padding: 2px 7px;
              border-radius: 6px;
              font-size: 12px;
              font-weight: 700;
              margin: 2px 4px 2px 0;
            }
            .badge-marfoo, .tag-fail { background: rgba(16,185,129,0.18); color: $primary; }
            .badge-mansoob, .tag-khabar { background: rgba(245,158,11,0.2); color: $gold; }
            .badge-majroor, .tag-mudaf { background: rgba(59,130,246,0.18); color: #60A5FA; }
            .badge-majzoom, .tag-naib { background: rgba(168,85,247,0.18); color: #C084FC; }
          </style>
        </head>
        <body>
          ${if (selectedTab == 0 || selectedTab == 1) bodyContent else ""}
        </body>
        </html>
    """.trimIndent()
}

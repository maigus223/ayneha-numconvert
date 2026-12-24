// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS

package com.maigus.ayneha.converter.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maigus.ayneha.converter.ui.theme.*

/** Les trois pages de l'application (1.4.0), avec la barre du bas : Convertir | En lettres | Chiffres. */
@Composable
fun OngletsScreen(onOpenPrivacy: () -> Unit) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = onglet != 0) { onglet = 0 }
    Column(Modifier.fillMaxSize().background(AppBg)) {
        Box(Modifier.weight(1f)) {
            when (onglet) {
                0 -> HomeScreen(onOpenPrivacy = onOpenPrivacy)
                1 -> LettresScreen()
                else -> ChiffresScreen()
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(AppPanel)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(56.dp)
        ) {
            listOf("Convertir", "En lettres", "Chiffres").forEachIndexed { i, nom ->
                val on = i == onglet
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onglet = i }
                        .drawBehind {
                            if (on) drawLine(AppCyan, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 3.dp.toPx())
                        }
                ) {
                    Text(
                        nom, color = if (on) AppCyan else AppCreamDim, fontSize = 14.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, fontFamily = BodyFontFamily
                    )
                }
            }
        }
    }
}

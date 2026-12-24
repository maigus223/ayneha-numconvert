// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS

package com.maigus.ayneha.converter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maigus.ayneha.converter.data.DIGIT_MAPS
import com.maigus.ayneha.converter.data.SCRIPT_ORDER
import com.maigus.ayneha.converter.data.Script
import com.maigus.ayneha.converter.ui.theme.*

private val NOMS = mapOf(
    Script.AYNEHA to "AYNEHA", Script.NKO to "N'ko", Script.ADLAM to "Adlam",
    Script.DOGON to "NÈNÈ", Script.AR to "Arabe", Script.FR to "Français"
)

/**
 * Page « Chiffres » (1.4.0) : les 10 chiffres dans les six écritures, une colonne par écriture,
 * 0 en haut et 9 tout en bas. AYNEHA à droite, en premier (lecture de droite à gauche),
 * puis les autres dans l'ordre du sélecteur de la page Convertir.
 */
@Composable
fun ChiffresScreen() {
    val colonnes = SCRIPT_ORDER.reversed() // de gauche à droite à l'écran : Français ... AYNEHA
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
            .padding(top = 14.dp, bottom = 16.dp)
    ) {
        Text(
            "AYNEHA NumConvert", color = AppGold, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            fontFamily = DisplayFontFamily, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Chiffres", color = AppCreamDim, fontSize = 12.sp, fontFamily = BodyFontFamily,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppPanel)
                .border(1.dp, AppPanelLine, RoundedCornerShape(14.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                colonnes.forEach { s ->
                    Text(NOMS.getValue(s), color = AppCreamDim, fontSize = 11.sp, fontFamily = BodyFontFamily,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            for (d in 0..9) {
                HorizontalDivider(color = AppPanelLine, thickness = 1.dp)
                Row(Modifier.fillMaxWidth().height(50.dp), verticalAlignment = Alignment.CenterVertically) {
                    colonnes.forEach { s ->
                        Text(
                            DIGIT_MAPS.getValue(s)[d],
                            color = if (s == Script.AYNEHA) AppGold else AppCream,
                            fontSize = if (s == Script.FR) 24.sp else 27.sp,
                            fontFamily = fontFamilyFor(s),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

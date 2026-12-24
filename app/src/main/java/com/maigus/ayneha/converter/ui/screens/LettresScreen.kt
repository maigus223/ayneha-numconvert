// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS

package com.maigus.ayneha.converter.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.maigus.ayneha.converter.R
import com.maigus.ayneha.converter.data.DIGIT_MAPS
import com.maigus.ayneha.converter.data.Lettres
import com.maigus.ayneha.converter.data.Script
import com.maigus.ayneha.converter.data.formatDigits
import com.maigus.ayneha.converter.ui.components.Keypad
import com.maigus.ayneha.converter.ui.theme.*
import java.io.File
import java.io.FileOutputStream

/** Un mot AYNEHA en ordre logique -> ordre d'affichage (Android traite ces caractères de gauche à droite). */
private fun visuel(mot: String): String = StringBuilder(mot).reverse().toString()

/**
 * Page « En lettres » (1.4.0) : on tape un nombre (0 à 999 999) sur le pavé AYNEHA ;
 * il s'écrit en toutes lettres en songhay, en AYNEHA (de droite à gauche) et en latin.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LettresScreen() {
    val context = LocalContext.current
    var value by remember { mutableStateOf("") }
    val n = value.toLongOrNull()
    val latin = n?.let { Lettres.latin(it) }
    val mots = n?.let { Lettres.motsAyneha(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp)
            .padding(top = 14.dp, bottom = 10.dp)
    ) {
        Text(
            "AYNEHA NumConvert", color = AppGold, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            fontFamily = DisplayFontFamily, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Text(
            "En lettres", color = AppCreamDim, fontSize = 12.sp, fontFamily = BodyFontFamily,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )

        // ---------- Le nombre ----------
        Carte {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("NOMBRE", color = AppCreamDim, fontSize = 11.sp, fontFamily = BodyFontFamily, modifier = Modifier.weight(1f))
                PetitBouton({ value = value.dropLast(1) }) {
                    Icon(Icons.Outlined.Backspace, contentDescription = "Effacer le dernier chiffre", tint = AppCreamDim, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(6.dp))
                PetitBouton({ value = "" }) { Text("C", color = AppCreamDim, fontSize = 13.sp, fontFamily = BodyFontFamily) }
            }
            Text(
                if (value.isEmpty()) DIGIT_MAPS.getValue(Script.AYNEHA)[0] else formatDigits(value, Script.AYNEHA),
                color = if (value.isEmpty()) AppCreamDim else AppGold, fontSize = 36.sp,
                fontFamily = AynehaFontFamily, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()
            )
            Text(
                if (value.isEmpty()) "" else formatDigits(value, Script.FR),
                color = AppCreamDim, fontSize = 13.sp, fontFamily = BodyFontFamily,
                textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))

        // ---------- En lettres : prend toute la place libre ----------
        Carte(Modifier.weight(1f)) {
            Text("EN LETTRES", color = AppCreamDim, fontSize = 11.sp, fontFamily = BodyFontFamily)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(8.dp))
                if (mots != null) {
                    // Les mots se suivent de droite à gauche et passent à la ligne si besoin.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mots.forEach { m ->
                                Text(visuel(m), color = AppCream, fontSize = 32.sp, fontFamily = AynehaFontFamily)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(latin ?: "", color = AppCreamDim, fontSize = 14.sp, fontFamily = BodyFontFamily, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                } else if (value.isNotEmpty()) {
                    Text("Nombre trop grand : jusqu'à 999 999.", color = AppCreamDim, fontSize = 14.sp, fontFamily = BodyFontFamily)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        // ---------- Copier / Partager en image ----------
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BoutonLigne("Copier", Modifier.weight(1f), enabled = mots != null) {
                copier(context, value, mots!!, latin!!)
            }
            BoutonLigne("Partager en image", Modifier.weight(1f), enabled = mots != null) {
                partager(context, value, mots!!, latin!!)
            }
        }
        Spacer(Modifier.height(10.dp))

        // ---------- Pavé AYNEHA, tout en bas ----------
        Keypad(
            script = Script.AYNEHA,
            onDigit = { d ->
                value = when {
                    value == "0" -> d.toString()
                    value.length >= 6 -> value
                    else -> value + d.toString()
                }
            }
        )
    }
}

@Composable
private fun Carte(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppPanel)
            .border(1.dp, AppPanelLine, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        content = content
    )
}

@Composable
private fun PetitBouton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, AppPanelLine, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) { content() }
}

@Composable
private fun BoutonLigne(texte: String, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, if (enabled) AppCyan else AppPanelLine, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(texte, color = if (enabled) AppCyan else AppCreamDim, fontSize = 14.sp, fontFamily = BodyFontFamily)
    }
}

private fun copier(context: Context, value: String, mots: List<String>, latin: String) {
    val texte = mots.joinToString(" ") + "\n" + latin + " (" + value + ")"
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("AYNEHA", texte))
    Toast.makeText(context, "Copié", Toast.LENGTH_SHORT).show()
}

/** Image : le nombre en chiffres AYNEHA, puis en lettres (AYNEHA de droite à gauche, et latin). */
private fun partager(context: Context, value: String, mots: List<String>, latin: String) {
    val l = 1080; val marge = 72f
    val police = ResourcesCompat.getFont(context, R.font.ayneha_pro) ?: Typeface.DEFAULT
    val titre = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF6600.toInt(); textSize = 54f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
    val chiffres = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = police; color = Color.BLACK; textSize = 120f }
    val ay = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = police; color = Color.BLACK; textSize = 84f }
    val gris = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF555555.toInt(); textSize = 38f }

    // Lignes de mots, de droite à gauche
    val espace = ay.measureText(" ") * 1.6f
    val lignes = ArrayList<MutableList<String>>(); var courante = mutableListOf<String>(); var largeur = 0f
    for (m in mots) {
        val v = visuel(m); val w = ay.measureText(v)
        if (courante.isNotEmpty() && largeur + espace + w > l - 2 * marge) { lignes.add(courante); courante = mutableListOf(); largeur = 0f }
        largeur += (if (courante.isEmpty()) 0f else espace) + w; courante.add(v)
    }
    lignes.add(courante)
    val fm = ay.fontMetrics; val hl = (fm.descent - fm.ascent) * 1.3f
    val h = (330 + lignes.size * hl + 160).toInt()
    val bmp = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    c.drawColor(Color.WHITE)
    c.drawText("AYNEHA NumConvert", (l - titre.measureText("AYNEHA NumConvert")) / 2f, 96f, titre)
    val nb = formatDigits(value, Script.AYNEHA)
    c.drawText(nb, l - marge - chiffres.measureText(nb), 260f, chiffres)
    val nbl = formatDigits(value, Script.FR)
    c.drawText(nbl, marge, 260f, gris)
    var y = 330f - fm.ascent
    for (ligne in lignes) {
        var x = l - marge
        for (v in ligne) { val w = ay.measureText(v); x -= w; c.drawText(v, x, y, ay); x -= espace }
        y += hl
    }
    c.drawText(latin, l - marge - gris.measureText(latin).coerceAtMost(l - 2 * marge), y + 30f, gris)

    val dossier = File(context.cacheDir, "partage").apply { mkdirs() }
    dossier.listFiles()?.forEach { it.delete() }
    val f = File(dossier, "ayneha_en_lettres_$value.png")
    FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bmp.recycle()
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f)
    val envoi = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(envoi, "Partager l'image AYNEHA").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

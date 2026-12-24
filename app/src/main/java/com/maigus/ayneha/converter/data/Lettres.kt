// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 MAIGUS

package com.maigus.ayneha.converter.data

/**
 * Les nombres en toutes lettres, en songhay (version 1.4.0).
 *
 * Source : le lexique de référence de l'auteur, « LEXIQUE-GLOBAL-LATIN-SONGHAY-04-AYNEHA »
 * (lexique 04, thème « Chiffres », 353 nombres de 0 à 999 999). Les mots et leur écriture AYNEHA
 * viennent de ce lexique ; les nombres qui n'y sont pas sont composés avec les mêmes règles :
 *  - de 1 à 9 seuls : affo, ihĩka, ihĩza, itaaci, iggu, iddu, iyye, yaaha, yagga (0 : yaada) ;
 *  - dizaines : iwoy, warãka, warãza, woytaaci, woygu, woydu, woyye, woyyaaha, woyyagga ;
 *  - « cĩdi » entre les dizaines et les unités (fo, hĩka, hĩza, taaci, gu, iddu, iyye, yaaha, yagga) ;
 *  - centaines : zãgu, zãgu hĩka... ; milliers : jẽber fo, jẽber hĩka, jẽber woy... ;
 *  - « ŋda » pour ajouter les centaines et les milliers.
 * Ces règles redonnent exactement les 353 nombres du lexique (vérifié un par un).
 */
object Lettres {
    const val MAXIMUM = 999_999L

    private val U = listOf("yaada", "affo", "ihĩka", "ihĩza", "itaaci", "iggu", "iddu", "iyye", "yaaha", "yagga")
    private val UC = listOf("", "fo", "hĩka", "hĩza", "taaci", "gu", "iddu", "iyye", "yaaha", "yagga")
    private val T = listOf("", "iwoy", "warãka", "warãza", "woytaaci", "woygu", "woydu", "woyye", "woyyaaha", "woyyagga")

    /** Écriture AYNEHA (ordre de lecture) de chaque mot, reprise du lexique 04. */
    private val AY: Map<String, String> = mapOf(
        "affo" to "\uDBFF\uDF9C\uDBFF\uDFB3\uDBFF\uDF9F",
        "cĩdi" to "\uDBFF\uDF93\uDBFF\uDFA7\uDBFF\uDF8B\uDBFF\uDF9E",
        "fo" to "\uDBFF\uDF89\uDBFF\uDF9F",
        "gu" to "\uDBFF\uDF98\uDBFF\uDFA0",
        "hĩka" to "\uDBFF\uDF9A\uDBFF\uDFA7\uDBFF\uDF99\uDBFF\uDF9C",
        "hĩza" to "\uDBFF\uDF9A\uDBFF\uDFA7\uDBFF\uDF91\uDBFF\uDF9C",
        "iddu" to "\uDBFF\uDF9E\uDBFF\uDFB7\uDBFF\uDFA0",
        "iggu" to "\uDBFF\uDF9E\uDBFF\uDFCD\uDBFF\uDFA0",
        "ihĩka" to "\uDBFF\uDF9E\uDBFF\uDF9A\uDBFF\uDFA7\uDBFF\uDF99\uDBFF\uDF9C",
        "ihĩza" to "\uDBFF\uDF9E\uDBFF\uDF9A\uDBFF\uDFA7\uDBFF\uDF91\uDBFF\uDF9C",
        "itaaci" to "\uDBFF\uDF9E\uDBFF\uDF8C\uDBFF\uDFA1\uDBFF\uDF93\uDBFF\uDF9E",
        "iwoy" to "\uDBFF\uDF9E\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCC",
        "iyye" to "\uDBFF\uDF9E\uDBFF\uDFCB\uDBFF\uDF9D",
        "jẽber" to "\uDBFF\uDF94\uDBFF\uDFA4\uDBFF\uDF86\uDBFF\uDF9D\uDBFF\uDFC0",
        "taaci" to "\uDBFF\uDF8C\uDBFF\uDFA1\uDBFF\uDF93\uDBFF\uDF9E",
        "warãka" to "\uDBFF\uDF8A\uDBFF\uDF9C\uDBFF\uDF8F\uDBFF\uDFA2\uDBFF\uDF99\uDBFF\uDF9C",
        "warãza" to "\uDBFF\uDF8A\uDBFF\uDF9C\uDBFF\uDF8F\uDBFF\uDFA2\uDBFF\uDF91\uDBFF\uDF9C",
        "woy" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCC",
        "woydu" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCC\uDBFF\uDF8B\uDBFF\uDFA0",
        "woygu" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCC\uDBFF\uDF98\uDBFF\uDFA0",
        "woytaaci" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCC\uDBFF\uDF8C\uDBFF\uDFA1\uDBFF\uDF93\uDBFF\uDF9E",
        "woyyaaha" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCB\uDBFF\uDFA1\uDBFF\uDF9A\uDBFF\uDF9C",
        "woyyagga" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCB\uDBFF\uDF9C\uDBFF\uDFCD\uDBFF\uDF9C",
        "woyye" to "\uDBFF\uDF8A\uDBFF\uDF9F\uDBFF\uDFCB\uDBFF\uDF9D",
        "yaada" to "\uDBFF\uDF97\uDBFF\uDFA1\uDBFF\uDF8B\uDBFF\uDF9C",
        "yaaha" to "\uDBFF\uDF97\uDBFF\uDFA1\uDBFF\uDF9A\uDBFF\uDF9C",
        "yagga" to "\uDBFF\uDF97\uDBFF\uDF9C\uDBFF\uDFCD\uDBFF\uDF9C",
        "zãgu" to "\uDBFF\uDF91\uDBFF\uDFA2\uDBFF\uDF98\uDBFF\uDFA0",
        "ŋda" to "\uDBFF\uDFD2\uDBFF\uDF8B\uDBFF\uDF9C",
    )

    private fun deux(n: Int): String {
        val t = n / 10; val u = n % 10
        if (t == 0) return U[u]
        return if (u == 0) T[t] else "${T[t]} cĩdi ${UC[u]}"
    }

    private fun deuxMult(n: Int): String {
        val t = n / 10; val u = n % 10
        if (t == 0) return UC[u]
        val tw = if (t == 1) "woy" else T[t]
        return if (u == 0) tw else "$tw cĩdi ${UC[u]}"
    }

    private fun trois(n: Int): String {
        val h = n / 100; val r = n % 100
        if (h == 0) return deux(r)
        val s = if (h == 1) "zãgu" else "zãgu ${UC[h]}"
        return if (r == 0) s else "$s ŋda ${deux(r)}"
    }

    /** Le nombre en toutes lettres, en écriture latine ; null s'il dépasse [MAXIMUM]. */
    fun latin(n: Long): String? {
        if (n < 0 || n > MAXIMUM) return null
        if (n == 0L) return U[0]
        val k = (n / 1000).toInt(); val r = (n % 1000).toInt()
        val parts = ArrayList<String>()
        if (k > 0) {
            val h = k / 100; val rr = k % 100
            var s = if (h > 0) "jẽber zãgu" + (if (h == 1) "" else " ${UC[h]}") else "jẽber ${deuxMult(rr)}"
            if (h > 0 && rr > 0) s += " ŋda jẽber ${deuxMult(rr)}"
            parts.add(s)
        }
        if (r > 0) parts.add(trois(r))
        return parts.joinToString(" ŋda ")
    }

    /** Les mots AYNEHA du nombre, dans l'ordre de lecture (chaque mot en ordre logique). */
    fun motsAyneha(n: Long): List<String>? = latin(n)?.split(" ")?.map { AY.getValue(it) }
}

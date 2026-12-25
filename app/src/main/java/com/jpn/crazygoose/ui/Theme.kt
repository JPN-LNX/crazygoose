package com.jpn.crazygoose.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.jpn.crazygoose.R
import com.jpn.crazygoose.game.CellType

// Ambiance sportive et dynamique : orange vif, vert pelouse, bleu ciel, lisibles en plein soleil.
private val Orange = Color(0xFFE2611B)
private val Grass = Color(0xFF2F8A3B)
private val Sky = Color(0xFF2C7FD0)

private val LightColors = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    secondary = Grass,
    onSecondary = Color.White,
    tertiary = Sky,
    background = Color(0xFFF6F7F2),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8ECE0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF27A36),
    onPrimary = Color(0xFF1A0D04),
    secondary = Color(0xFF62C26C),
    tertiary = Color(0xFF6FB2F0),
    background = Color(0xFF151912),
    surface = Color(0xFF1E231A),
    surfaceVariant = Color(0xFF2C3327),
)

/** Couleurs des pions, une par joueur (10 joueurs au maximum). */
val PawnColors = listOf(
    Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFF43A047), Color(0xFF8E24AA),
    Color(0xFFFB8C00), Color(0xFF00ACC1), Color(0xFFD81B60), Color(0xFF6D4C41), Color(0xFF546E7A),
)

fun pawnColor(index: Int): Color = PawnColors[index.mod(PawnColors.size)]

/** Trait sombre des cases et des pictos, le même que celui de Zoé. */
val CellInk = Color(0xFF1F2A44)

/** Couleur franche de chaque case : on reconnaît le type de case de loin. */
fun cellColor(type: CellType): Color = when (type) {
    CellType.DEPART -> Color(0xFF3DBE5A)
    CellType.ARRIVEE -> Color(0xFFFFC93C)
    CellType.EXERCICE -> Color(0xFFFFF6E0)
    CellType.OIE -> Color(0xFFFFE14D)
    CellType.BONUS -> Color(0xFF8BE06A)
    CellType.RECUL -> Color(0xFFFF8A65)
    CellType.PRISON -> Color(0xFFA9B4C6)
    CellType.DEFI_COLLECTIF -> Color(0xFFFFA94D)
    CellType.PAUSE_EAU -> Color(0xFF55C8F5)
    CellType.JOKER -> Color(0xFFC49BFF)
    CellType.DUEL -> Color(0xFFFF6B86)
}

/**
 * Dessin affiché sur la case. Les pictos viennent des SVG de design/cases ; Zoé occupe les cases de l'Oie
 * et l'arrivée. Pour retoucher un picto, modifiez le SVG puis lancez design/mascotte/outils/generer.sh.
 */
@DrawableRes
fun cellIcon(type: CellType): Int = when (type) {
    CellType.DEPART -> R.drawable.case_depart
    CellType.ARRIVEE -> R.drawable.zoe_victoire
    CellType.EXERCICE -> R.drawable.case_exercice
    CellType.OIE -> R.drawable.zoe_prete
    CellType.BONUS -> R.drawable.case_bonus
    CellType.RECUL -> R.drawable.case_recul
    CellType.PRISON -> R.drawable.case_prison
    CellType.DEFI_COLLECTIF -> R.drawable.case_tous
    CellType.PAUSE_EAU -> R.drawable.case_eau
    CellType.JOKER -> R.drawable.case_joker
    CellType.DUEL -> R.drawable.case_duel
}

@Composable
fun CrazyGooseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}

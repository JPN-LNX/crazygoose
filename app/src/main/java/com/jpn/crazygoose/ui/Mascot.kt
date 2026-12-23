package com.jpn.crazygoose.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jpn.crazygoose.R
import com.jpn.crazygoose.game.CellType
import com.jpn.crazygoose.game.Game
import com.jpn.crazygoose.game.Phase

/**
 * Les humeurs de Zoé, la mascotte. Les dessins viennent des SVG de design/mascotte :
 * pour en retoucher un, modifiez le SVG puis lancez design/mascotte/outils/generer.sh.
 */
enum class Humeur(@DrawableRes val image: Int, val description: String) {
    PRETE(R.drawable.zoe_prete, "Zoé, prête à bouger"),
    ESSOUFFLEE(R.drawable.zoe_essoufflee, "Zoé, essoufflée"),
    BOUDEUSE(R.drawable.zoe_boudeuse, "Zoé, boudeuse"),
    FIERE(R.drawable.zoe_fiere, "Zoé, fière de son bouclier"),
    VICTOIRE(R.drawable.zoe_victoire, "Zoé fête la victoire"),
}

/** L'humeur de Zoé selon ce qui arrive sur le plateau. Toutes les règles d'humeur sont ici. */
fun humeurPour(game: Game, phase: Phase): Humeur = when (phase) {
    is Phase.Finished -> Humeur.VICTOIRE
    is Phase.Prison -> Humeur.BOUDEUSE
    is Phase.Notice -> when {
        phase.message.startsWith("Bouclier utilisé") -> Humeur.FIERE
        phase.cell == CellType.RECUL || phase.cell == CellType.PRISON -> Humeur.BOUDEUSE
        phase.cell == CellType.PAUSE_EAU -> Humeur.ESSOUFFLEE
        else -> Humeur.PRETE
    }
    is Phase.AwaitRoll -> if (game.hasShield(phase.player)) Humeur.FIERE else Humeur.PRETE
    else -> Humeur.PRETE
}

/** Zoé dans l'humeur donnée, à la hauteur donnée (la largeur suit ses proportions). */
@Composable
fun Mascot(humeur: Humeur, height: Int, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(humeur.image),
        contentDescription = humeur.description,
        modifier = modifier.height(height.dp),
    )
}

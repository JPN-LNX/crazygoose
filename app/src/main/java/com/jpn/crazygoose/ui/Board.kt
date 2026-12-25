package com.jpn.crazygoose.ui

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jpn.crazygoose.game.CellType
import com.jpn.crazygoose.game.Game
import com.jpn.crazygoose.game.Phase
import kotlinx.coroutines.delay
import kotlin.random.Random

private val Glow = Color(0xFFFF8A1F)

/** Faux quand l'utilisateur a coupé les animations dans les réglages d'Android. */
@Composable
fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f }
}

/**
 * Plateau en serpentin : les rangées alternent de gauche à droite puis de droite à gauche.
 * Les pions avancent case par case, et la case du joueur dont c'est le tour brille.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoardView(game: Game, version: Int) {
    val animate = animationsEnabled()
    // Case où chaque pion est dessiné : elle rattrape la vraie position une case à la fois.
    val shown = remember(game) { mutableStateMapOf<Int, Int>().apply { game.players.indices.forEach { put(it, game.position(it)) } } }
    LaunchedEffect(version) {
        while (true) {
            val late = game.players.indices.filter { shown[it] != game.position(it) }
            if (late.isEmpty()) break
            late.forEach { p ->
                val at = shown[p] ?: 0
                val target = game.position(p)
                shown[p] = if (animate) at + if (target > at) 1 else -1 else target
            }
            if (animate) delay(180)
        }
    }
    val phase = game.phase
    val turnCell = if (phase is Phase.Finished) null else shown[phase.player]

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = (maxWidth / 64.dp).toInt().coerceIn(6, 10)
        val rows = game.board.cells.indices.toList().chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            rows.forEachIndexed { r, row ->
                val ordered = if (r % 2 == 0) row else row.reversed()
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    // Les cases manquantes de la dernière rangée gardent l'alignement.
                    val padding = columns - row.size
                    if (r % 2 == 1) repeat(padding) { Box(Modifier.weight(1f)) }
                    ordered.forEach { index ->
                        val here = game.players.indices.filter { shown[it] == index }
                        BoardCell(
                            type = game.board[index],
                            index = index,
                            isTurn = index == turnCell,
                            animate = animate,
                            modifier = Modifier.weight(1f),
                        ) {
                            FlowRow(Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)) {
                                here.forEach { key(it) { HoppingPawn(game.players[it], animate) } }
                            }
                        }
                    }
                    if (r % 2 == 0) repeat(padding) { Box(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    type: CellType,
    index: Int,
    isTurn: Boolean,
    animate: Boolean,
    modifier: Modifier,
    pawns: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val glow = if (isTurn && animate) {
        rememberInfiniteTransition(label = "tour").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "halo",
        )
    } else null
    Box(
        modifier
            .aspectRatio(1f)
            .drawBehind {
                if (!isTurn) return@drawBehind
                val glow = glow?.value ?: 0f
                // Halo orange qui grandit et s'efface, autour d'un contour fixe.
                val grow = 10.dp.toPx() * glow
                drawRoundRect(
                    Glow.copy(alpha = 0.8f * (1f - glow)),
                    topLeft = Offset(-grow, -grow),
                    size = Size(size.width + 2 * grow, size.height + 2 * grow),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx() + grow),
                )
                val ring = 5.dp.toPx()
                drawRoundRect(
                    Glow,
                    topLeft = Offset(-ring, -ring),
                    size = Size(size.width + 2 * ring, size.height + 2 * ring),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx() + ring),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()),
                )
            }
            .background(cellColor(type), shape)
            .border(2.dp, CellInk, shape),
    ) {
        val zoe = type == CellType.OIE || type == CellType.ARRIVEE
        val exercise = type == CellType.EXERCICE
        Image(
            painter = painterResource(cellIcon(type)),
            contentDescription = type.label,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(if (exercise) 0.46f else if (zoe) 0.84f else 0.7f)
                .alpha(if (exercise) 0.35f else 1f),
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .sizeIn(minWidth = 16.dp, minHeight = 16.dp)
                .background(CellInk, RoundedCornerShape(topStart = 9.dp, bottomEnd = 7.dp))
                .padding(horizontal = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Text("$index", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        pawns()
    }
}

/** Pion qui retombe en rebondissant chaque fois qu'il arrive sur une nouvelle case. */
@Composable
private fun HoppingPawn(player: com.jpn.crazygoose.game.Player, animate: Boolean) {
    val hop = remember { Animatable(if (animate) 1f else 0f) }
    LaunchedEffect(Unit) { hop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }
    Box(
        Modifier
            .graphicsLayer {
                translationY = -10.dp.toPx() * hop.value
                scaleX = 1f + 0.3f * hop.value
                scaleY = 1f + 0.3f * hop.value
            }
            .border(1.5.dp, CellInk, androidx.compose.foundation.shape.CircleShape),
    ) { Pawn(player, size = 14) }
}

/** La carte d'exercice arrive en se retournant, comme une case qu'on retourne. */
@Composable
fun FlipIn(key: Any, content: @Composable () -> Unit) {
    val animate = animationsEnabled()
    val angle = remember(key) { Animatable(if (animate) 90f else 0f) }
    LaunchedEffect(key) { angle.animateTo(0f, tween(450)) }
    Box(Modifier.graphicsLayer { rotationY = angle.value; cameraDistance = 12f * density }) { content() }
}

/** Confettis sur une case Bonus, petit nuage gris sur une case Recul. Ne fait rien pour les autres cases. */
@Composable
fun CellEffect(cell: CellType, key: Any, modifier: Modifier = Modifier) {
    if (cell != CellType.BONUS && cell != CellType.RECUL) return
    if (!animationsEnabled()) return
    val t = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { t.animateTo(1f, tween(if (cell == CellType.BONUS) 1800 else 1500, easing = LinearEasing)) }
    if (t.value >= 1f) return
    if (cell == CellType.BONUS) Confetti(t.value, key, modifier) else Cloud(t.value, modifier)
}

private val ConfettiColors = listOf(
    Color(0xFFFF6B86), Color(0xFF55C8F5), Color(0xFFFFE14D), Color(0xFFC49BFF), Color(0xFF8BE06A), Color(0xFFFFA94D),
)

private class Bit(val x: Float, val speed: Float, val drift: Float, val spin: Float, val color: Color, val w: Float)

@Composable
private fun Confetti(t: Float, key: Any, modifier: Modifier) {
    val bits = remember(key) {
        val rnd = Random(key.hashCode())
        List(48) {
            Bit(rnd.nextFloat(), 0.7f + rnd.nextFloat() * 0.6f, rnd.nextFloat() * 2 - 1, rnd.nextFloat() * 720 - 360,
                ConfettiColors[it % ConfettiColors.size], 6f + rnd.nextFloat() * 5f)
        }
    }
    Canvas(modifier.fillMaxSize()) {
        val fade = if (t > 0.75f) (1f - t) / 0.25f else 1f
        bits.forEach { b ->
            val y = -20f + (size.height + 40f) * t * b.speed
            val x = size.width * b.x + b.drift * 40f * t
            val s = b.w.dp.toPx() / 2
            rotate(b.spin * t, Offset(x, y)) {
                drawRect(b.color.copy(alpha = fade), topLeft = Offset(x - s, y - s / 2), size = Size(2 * s, s))
            }
        }
    }
}

@Composable
private fun Cloud(t: Float, modifier: Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val alpha = when {
            t < 0.2f -> t / 0.2f
            t > 0.7f -> (1f - t) / 0.3f
            else -> 1f
        } * 0.85f
        val r = 22.dp.toPx()
        val cx = size.width * 0.5f + 30.dp.toPx() * (t - 0.5f)
        val cy = 36.dp.toPx() - 8.dp.toPx() * t
        val grey = Color(0xFF9AA6BA).copy(alpha = alpha)
        drawCircle(grey, r, Offset(cx - r, cy + r * 0.3f))
        drawCircle(grey, r * 1.3f, Offset(cx, cy))
        drawCircle(grey, r, Offset(cx + r * 1.1f, cy + r * 0.3f))
        // Trois gouttes de pluie sous le nuage.
        val rain = Color(0xFF55C8F5).copy(alpha = alpha)
        listOf(-0.8f, 0f, 0.8f).forEachIndexed { i, dx ->
            val fall = ((t * 3 + i * 0.33f) % 1f) * 30.dp.toPx()
            drawCircle(rain, 3.dp.toPx(), Offset(cx + dx * r, cy + r * 1.4f + fall))
        }
    }
}

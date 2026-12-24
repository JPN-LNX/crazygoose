package com.jpn.crazygoose.game

import kotlin.random.Random

/**
 * Tire des exercices réalisables avec le matériel coché, adaptés à l'âge, au type de case et au nombre de joueurs,
 * en évitant les répétitions récentes.
 */
class ExercisePicker(
    private val pool: List<Exercise>,
    equipment: Set<Equipment>,
    private val random: Random,
    indoor: Boolean = false,
) {
    private val excludedPlace = if (indoor) Place.DEHORS else Place.DEDANS
    private val available = equipment + Equipment.AUCUN
    private val recent = ArrayDeque<String>()

    /**
     * Fiches possibles pour [mode] avec [players] joueurs. S'il n'y a aucun jeu de duel ou collectif possible,
     * on se rabat sur les exercices individuels, que tout le monde fait alors ensemble.
     */
    fun candidates(youngest: AgeGroup, mode: Mode = Mode.SOLO, players: Int = 1): List<Exercise> {
        val matching = pool.filter {
            it.place != excludedPlace && mode in it.modes && it.minPlayers <= players && available.containsAll(it.equipment) && it.minAge <= youngest
        }
        if (matching.isNotEmpty()) return matching
        if (mode != Mode.SOLO) return candidates(youngest, Mode.SOLO, players)
        return pool.filter { Mode.SOLO in it.modes && it.equipment.isEmpty() && it.minAge == AgeGroup.AGE_3_5 && it.place != excludedPlace }
    }

    fun pick(youngest: AgeGroup, mode: Mode = Mode.SOLO, players: Int = 1): Exercise =
        pickSeveral(youngest, 1, mode, players).first()

    fun pickSeveral(youngest: AgeGroup, count: Int, mode: Mode = Mode.SOLO, players: Int = 1): List<Exercise> {
        val all = candidates(youngest, mode, players)
        val fresh = all.filter { it.id !in recent }.shuffled(random)
        val stale = all.filter { it.id in recent }.shuffled(random)
        val picked = (fresh + stale).take(count)
        picked.forEach(::remember)
        return picked
    }

    private fun remember(exercise: Exercise) {
        recent.addLast(exercise.id)
        while (recent.size > RECENT_MEMORY) recent.removeFirst()
    }

    private companion object {
        const val RECENT_MEMORY = 6
    }
}

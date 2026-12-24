package com.jpn.crazygoose.game

import com.jpn.crazygoose.game.AgeGroup.AGE_10_13
import com.jpn.crazygoose.game.AgeGroup.AGE_14_17
import com.jpn.crazygoose.game.AgeGroup.AGE_3_5
import com.jpn.crazygoose.game.AgeGroup.AGE_6_9
import com.jpn.crazygoose.game.Category.ADRESSE
import com.jpn.crazygoose.game.Category.AVENTURE
import com.jpn.crazygoose.game.Category.CARDIO
import com.jpn.crazygoose.game.Category.COORDINATION
import com.jpn.crazygoose.game.Category.EQUILIBRE
import com.jpn.crazygoose.game.Category.JEU
import com.jpn.crazygoose.game.Category.RENFORCEMENT
import com.jpn.crazygoose.game.Category.SOUPLESSE
import com.jpn.crazygoose.game.Equipment.BALLON
import com.jpn.crazygoose.game.Equipment.BALLON_MOUSSE
import com.jpn.crazygoose.game.Equipment.BANC
import com.jpn.crazygoose.game.Equipment.BANDEAU
import com.jpn.crazygoose.game.Equipment.BATON
import com.jpn.crazygoose.game.Equipment.BILLES
import com.jpn.crazygoose.game.Equipment.BOULES
import com.jpn.crazygoose.game.Equipment.BOUTEILLES
import com.jpn.crazygoose.game.Equipment.CERCEAU
import com.jpn.crazygoose.game.Equipment.CORDE
import com.jpn.crazygoose.game.Equipment.CUILLERE
import com.jpn.crazygoose.game.Equipment.ELASTIQUE
import com.jpn.crazygoose.game.Equipment.EPONGE
import com.jpn.crazygoose.game.Equipment.FOULARD
import com.jpn.crazygoose.game.Equipment.FRISBEE
import com.jpn.crazygoose.game.Equipment.GOBELETS
import com.jpn.crazygoose.game.Equipment.GROSSE_CORDE
import com.jpn.crazygoose.game.Equipment.PINCES
import com.jpn.crazygoose.game.Equipment.PLOTS
import com.jpn.crazygoose.game.Equipment.RAQUETTES
import com.jpn.crazygoose.game.Equipment.SEAU
import com.jpn.crazygoose.game.Equipment.SERVIETTES
import com.jpn.crazygoose.game.Equipment.TRAMPOLINE
import com.jpn.crazygoose.game.Mode.COLLECTIF
import com.jpn.crazygoose.game.Mode.DUEL

private const val TOUCHER = " On attrape d'une tape légère sur le bras ou le dos, jamais en poussant ni en tenant."

/**
 * Bibliothèque validée par JPN (avis des 18 et 19 décembre 2026) : 52 exercices individuels, 25 jeux à plusieurs
 * et 14 épreuves d'aventure.
 * Exclus d'office : sauts depuis une hauteur et contact physique, sauf la tape légère des jeux de poursuite.
 */
object ExerciseLibrary {
    /** Fiches qui demandent de l'espace, de l'eau, un arbre ou des lancers : elles ne sortent pas à l'intérieur. */
    private val outdoorOnly = setOf(
        "tour-jardin", "dribbles", "tirs-cible", "passes-mur", "conduite", "trampoline", "demi-tours", "corde",
        "corde-pied", "transport-eau", "slalom", "sprints", "frisbee",
        "echanges", "attrape-queue", "beret", "soleil", "course-crabes", "relais-seau", "passe-a-dix", "joueur-cible",
        "forteresse", "toro", "horloge", "balle-assise", "colin-maillard", "petanque", "chat-perche", "chat-glace",
        "epervier", "minuit-bergerie", "chandelle",
        "gobelet-main", "parcours-combattant", "parcours-puzzle", "tresor-eponge", "radeau", "tir-corde",
    )

    /** Fiches prévues pour l'intérieur seulement. */
    private val indoorOnly = setOf("billes-pieds")

    private fun placeOf(id: String) = when (id) {
        in outdoorOnly -> Place.DEHORS
        in indoorOnly -> Place.DEDANS
        else -> Place.PARTOUT
    }

    private fun ex(
        id: String, name: String, instruction: String, category: Category, minAge: AgeGroup,
        reps: Int? = null, vararg equipment: Equipment,
    ) = Exercise(id, name, instruction, category, equipment.toSet(), minAge, reps, place = placeOf(id))

    private fun game(
        id: String, name: String, rule: String, modes: Set<Mode>, minAge: AgeGroup,
        minPlayers: Int, seconds: Int, vararg equipment: Equipment,
        category: Category = JEU,
    ) = Exercise(id, name, rule, category, equipment.toSet(), minAge, modes = modes, minPlayers = minPlayers, seconds = seconds, place = placeOf(id))

    private fun aventure(
        id: String, name: String, rule: String, modes: Set<Mode>, minAge: AgeGroup, seconds: Int, vararg equipment: Equipment,
        minPlayers: Int = 2,
    ) = game(id, name, rule, modes, minAge, minPlayers, seconds, *equipment, category = AVENTURE)

    private val duel = setOf(DUEL)
    private val collectif = setOf(COLLECTIF)
    private val duelOuCollectif = setOf(DUEL, COLLECTIF)

    val exercises: List<Exercise> = listOf(
        // Sans matériel
        ex("sauts-etoile", "Sauts en étoile", "Saute en écartant bras et jambes, puis reviens pieds joints.", CARDIO, AGE_3_5, 20),
        ex("course-sur-place", "Course sur place", "Cours sur place en montant bien les genoux.", CARDIO, AGE_3_5),
        ex("squats", "Squats", "Pieds écartés, plie les genoux comme pour t'asseoir, puis remonte.", RENFORCEMENT, AGE_3_5, 12),
        ex("grenouille", "Sauts de grenouille", "Accroupis-toi, mains au sol, puis saute vers l'avant.", CARDIO, AGE_3_5, 8),
        ex("flamant", "Le flamant rose", "Tiens-toi sur un pied, bras écartés.", EQUILIBRE, AGE_3_5),
        ex("pas-chasses", "Pas chassés", "Déplace-toi sur le côté en pas chassés, aller et retour.", COORDINATION, AGE_3_5),
        ex("ours", "La marche de l'ours", "Marche à quatre pattes, genoux décollés du sol.", RENFORCEMENT, AGE_3_5),
        ex("crabe", "La marche du crabe", "Assis, mains derrière toi, soulève les fesses et avance.", RENFORCEMENT, AGE_6_9),
        ex("planche", "La planche", "En appui sur les avant-bras et les pieds, garde le corps bien droit.", RENFORCEMENT, AGE_6_9),
        ex("pompes", "Pompes", "Mains au sol, descends la poitrine puis pousse. Genoux au sol si besoin.", RENFORCEMENT, AGE_10_13, 8),
        ex("fentes", "Fentes", "Fais un grand pas en avant, plie les deux genoux, puis change de jambe.", RENFORCEMENT, AGE_6_9, 10),
        ex("touche-pieds", "Touche tes pieds", "Jambes tendues, descends doucement les mains vers tes pieds.", SOUPLESSE, AGE_3_5),
        ex("moulins", "Moulins à vent", "Fais de grands cercles avec les bras, vers l'avant puis vers l'arrière.", SOUPLESSE, AGE_3_5),
        ex("statue", "La statue", "Cours sur place, puis fige-toi chaque fois que tu comptes jusqu'à 5.", COORDINATION, AGE_3_5),
        ex("sauts-cote", "Sauts sur le côté", "Pieds joints, saute à droite puis à gauche d'une ligne imaginaire.", CARDIO, AGE_3_5, 16),
        ex("chaise", "La chaise", "Dos contre un mur ou un arbre, cuisses à l'horizontale, tiens la position.", RENFORCEMENT, AGE_10_13),
        ex("avion", "L'avion", "Sur un pied, penche-toi en avant, bras écartés comme des ailes.", EQUILIBRE, AGE_6_9),
        ex("danse", "Danse libre", "Danse comme tu veux, sans t'arrêter.", CARDIO, AGE_3_5),
        ex("tour-jardin", "Le tour du jardin", "Fais un tour en courant et reviens à ta place.", CARDIO, AGE_3_5),
        ex("lapin", "Sauts de lapin", "Pieds joints, avance par petits sauts.", CARDIO, AGE_3_5, 10),
        ex("ligne", "Marche sur une ligne", "Marche en posant le talon contre la pointe de l'autre pied.", EQUILIBRE, AGE_3_5),
        ex("pont", "Pont fessier", "Allongé sur le dos, genoux pliés, soulève les fesses puis redescends.", RENFORCEMENT, AGE_6_9, 12),
        ex("superman", "Superman", "Allongé sur le ventre, décolle les bras et les jambes du sol.", RENFORCEMENT, AGE_6_9),
        ex("boxe", "Boxe dans le vide", "Donne des coups de poing rapides dans le vide en sautillant.", CARDIO, AGE_6_9),
        ex("sauts-groupes", "Sauts groupés", "Saute en ramenant les genoux vers la poitrine.", CARDIO, AGE_10_13, 8),
        ex("genoux", "Montées de genoux rapides", "Monte les genoux le plus vite possible.", CARDIO, AGE_6_9),
        ex("chat-vache", "Le chat et la vache", "À quatre pattes, arrondis puis creuse le dos lentement.", SOUPLESSE, AGE_3_5, 8),
        ex("animal", "Imite un animal", "Déplace-toi comme un animal : kangourou, éléphant, serpent…", COORDINATION, AGE_3_5),
        ex("croises", "Mains-pieds croisés", "Touche ton genou droit avec la main gauche, puis l'inverse.", COORDINATION, AGE_6_9, 16),

        // Avec matériel
        ex("dribbles", "Dribbles", "Fais rebondir le ballon sans le perdre.", ADRESSE, AGE_6_9, null, BALLON),
        ex("tirs-cible", "Tirs vers une cible", "Vise un arbre ou un plot avec le ballon, à 5 pas.", ADRESSE, AGE_3_5, 6, BALLON),
        ex("passes-mur", "Passes contre un mur", "Lance le ballon contre un mur et rattrape-le.", ADRESSE, AGE_6_9, 10, BALLON),
        ex("conduite", "Conduite de balle", "Pousse le ballon avec les pieds sur un aller-retour.", COORDINATION, AGE_3_5, null, BALLON),
        ex("ballon-genoux", "Ballon entre les genoux", "Saute en gardant le ballon serré entre les genoux.", COORDINATION, AGE_6_9, 6, BALLON),
        ex("trampoline", "Sauts sur le trampoline", "Saute en comptant tes sauts, bien au centre.", CARDIO, AGE_3_5, 20, TRAMPOLINE),
        ex("demi-tours", "Demi-tours sautés", "Sur le trampoline, saute en faisant un demi-tour.", COORDINATION, AGE_6_9, 6, TRAMPOLINE),
        ex("corde", "Corde à sauter", "Saute à la corde, pieds joints.", CARDIO, AGE_6_9, 20, CORDE),
        ex("corde-pied", "Corde sur un pied", "Saute à la corde sur un pied, puis sur l'autre.", CARDIO, AGE_10_13, 10, CORDE),
        ex("baton-equilibre", "Bâton en équilibre", "Tiens le bâton debout sur ta main sans qu'il tombe.", ADRESSE, AGE_3_5, null, BATON),
        ex("sauts-baton", "Sauts par-dessus le bâton", "Bâton posé au sol, saute par-dessus d'avant en arrière.", CARDIO, AGE_3_5, 10, BATON),
        ex("lancers-seau", "Lancers dans le seau", "Lance des balles ou des pommes de pin dans le seau, à 3 pas.", ADRESSE, AGE_3_5, 8, SEAU),
        ex("transport-eau", "Transport d'eau", "Remplis un gobelet au seau et va le vider plus loin sans renverser.", COORDINATION, AGE_3_5, 3, SEAU),
        ex("slalom", "Slalom", "Fais un slalom entre les plots, aller et retour.", CARDIO, AGE_3_5, null, PLOTS),
        ex("sprints", "Sprints entre deux plots", "Cours d'un plot à l'autre, placés à 10 pas.", CARDIO, AGE_6_9, 6, PLOTS),
        ex("hula-hoop", "Hula-hoop", "Fais tourner le cerceau autour de ta taille.", COORDINATION, AGE_6_9, null, CERCEAU),
        ex("dedans-dehors", "Sauts dedans-dehors", "Cerceau au sol, saute dedans puis dehors.", CARDIO, AGE_3_5, 10, CERCEAU),
        ex("frisbee", "Lancers de frisbee", "Lance le frisbee le plus loin possible puis va le chercher.", ADRESSE, AGE_3_5, 4, FRISBEE),
        ex("tirage-elastique", "Tirage élastique", "Tends l'élastique devant toi en écartant les bras.", RENFORCEMENT, AGE_14_17, 12, ELASTIQUE),
        ex("squats-elastique", "Squats à l'élastique", "Pieds sur l'élastique, fais des squats en le tenant aux épaules.", RENFORCEMENT, AGE_14_17, 12, ELASTIQUE),
        ex("marche", "Montées de marche", "Monte et descends d'une marche ou d'un banc stable.", CARDIO, AGE_3_5, 16, BANC),
        ex("dips", "Dips sur le banc", "Mains sur le bord du banc, plie puis tends les bras.", RENFORCEMENT, AGE_14_17, 8, BANC),
        ex("jongles", "Jongles à la raquette", "Fais rebondir la balle sur ta raquette.", ADRESSE, AGE_6_9, 10, RAQUETTES),
    )

    val games: List<Exercise> = listOf(
        game("echanges", "Échanges à deux", "Renvoyez-vous la balle à la raquette sans la laisser tomber. Le premier qui la rate a perdu.", duel, AGE_6_9, 2, 60, RAQUETTES),
        game("attrape-queue", "Attrape-queue", "Chacun glisse un foulard à l'arrière de sa ceinture. Le premier qui attrape celui de l'autre gagne.", duelOuCollectif, AGE_3_5, 2, 90, FOULARD),
        game("beret", "Le béret", "Un foulard au milieu, chacun à 5 pas. Au signal, le premier qui le ramène dans son camp gagne.", duel, AGE_3_5, 2, 60, FOULARD),
        game("soleil", "1, 2, 3 Soleil", "Le joueur dont c'est le tour compte face à un arbre ; les autres avancent et se figent quand il se retourne. Celui qui bouge retourne au départ.", collectif, AGE_3_5, 3, 180),
        game("pfc-pieds", "Pierre-feuille-ciseaux des pieds", "Pieds joints = pierre, écartés = feuille, croisés = ciseaux. On saute et on montre en même temps, en 3 manches.", duel, AGE_6_9, 2, 60),
        game("mime-sport", "Mime un sport", "Le joueur dont c'est le tour mime un sport ; les autres devinent, puis tout le monde le mime 20 secondes.", collectif, AGE_3_5, 2, 90),
        game("statues-musicales", "Statues musicales", "Le joueur dont c'est le tour chante ; tout le monde danse et se fige dès qu'il s'arrête.", collectif, AGE_3_5, 3, 120),
        game("course-crabes", "Course de crabes", "Course en marche du crabe jusqu'à un arbre et retour.", duel, AGE_6_9, 2, 60),
        game("cuillere", "Course à la cuillère", "Une balle ou une pomme de pin dans une cuillère, aller-retour sans la faire tomber.", duelOuCollectif, AGE_3_5, 2, 90, CUILLERE),
        game("relais-seau", "Relais du seau", "Deux équipes transportent des objets un par un jusqu'au seau ; la première qui a tout transporté gagne.", collectif, AGE_3_5, 2, 180, SEAU),
        game("passe-a-dix", "La passe à dix", "Deux équipes ; il faut réussir 10 passes de suite sans que l'autre équipe intercepte le ballon.", collectif, AGE_6_9, 4, 180, BALLON),
        game("joueur-cible", "Joueur cible", "Un joueur se déplace dans une zone ; les autres se font des passes et doivent le toucher au ballon mousse sous les genoux. Chacun passe cible à son tour.", collectif, AGE_6_9, 3, 180, BALLON_MOUSSE),
        game("forteresse", "L'attaque de la forteresse", "Des plots ou bouteilles forment une forteresse défendue par un gardien ; les attaquants doivent les faire tomber au ballon.", collectif, AGE_6_9, 3, 180, BALLON, PLOTS),
        game("toro", "Le toro au pied", "Les joueurs se passent le ballon au pied ; le toro au centre doit l'intercepter, sans toucher les joueurs. Celui qui a raté sa passe devient toro.", collectif, AGE_6_9, 3, 180, BALLON),
        game("horloge", "L'horloge", "Les joueurs en cercle se passent le ballon pendant qu'un coureur fait le tour du cercle. Qui gagne : le ballon ou le coureur ?", collectif, AGE_6_9, 4, 120, BALLON),
        game("balle-assise", "Balle assise", "On lance le ballon mousse sur les autres sous les genoux ; touché, on s'assoit, et on revient en jeu en interceptant une balle.", collectif, AGE_6_9, 3, 180, BALLON_MOUSSE),
        game("colin-maillard", "Colin-maillard à la corde", "Les yeux bandés, un joueur suit une corde tendue entre deux arbres ; les autres l'appellent pour le guider jusqu'à un objet.", collectif, AGE_3_5, 2, 120, CORDE, BANDEAU),
        game("cache-cache", "Cache-cache", "Un joueur compte jusqu'à 30 ; les autres se cachent, puis il les trouve en les nommant.", collectif, AGE_3_5, 3, 300),
        game("gue", "Le gué", "Des cerceaux, des dessins à la craie ou des objets posés au sol forment des pierres dans une rivière ; traversez sans mettre le pied dans l'eau, en variant les sauts.", collectif, AGE_3_5, 2, 120),
        game("petanque", "Pétanque de jardin", "Avec des boules en plastique ou des balles : qui s'approche le plus du cochonnet ?", duelOuCollectif, AGE_3_5, 2, 180, BOULES),
        game("chat-perche", "Chat perché", "Le chat poursuit les autres ; on est à l'abri tant qu'on est perché (sur une marche basse, une souche). Le premier attrapé devient chat.$TOUCHER", collectif, AGE_3_5, 3, 180),
        game("chat-glace", "Chat glacé", "Un joueur attrapé se fige ; un autre le délivre en passant sous ses jambes ou en lui tapant la main.$TOUCHER", collectif, AGE_3_5, 4, 180),
        game("epervier", "L'épervier", "Les joueurs traversent le terrain d'un côté à l'autre ; l'épervier au milieu doit les attraper, et chaque joueur attrapé le rejoint.$TOUCHER", collectif, AGE_6_9, 4, 180, PLOTS),
        game("minuit-bergerie", "Minuit dans la bergerie", "Les moutons demandent « Loup, quelle heure est-il ? » ; à « Minuit ! », le loup les poursuit jusqu'à la bergerie.$TOUCHER", collectif, AGE_3_5, 3, 180),
        game("chandelle", "La chandelle", "En cercle, assis ; un joueur fait le tour et dépose un foulard derrière quelqu'un, qui doit le rattraper avant qu'il prenne sa place.$TOUCHER", collectif, AGE_3_5, 4, 180, FOULARD),
    )

    /** Épreuves d'aventure en équipe : endurance, parcours et adresse. Le gagnant reçoit un bouclier. */
    val adventures: List<Exercise> = listOf(
        aventure("porteurs-eau", "Les porteurs d'eau", "Bras tendus devant soi, on tient une bouteille d'eau dans chaque main. Le dernier qui baisse les bras gagne.", duelOuCollectif, AGE_10_13, 180, BOUTEILLES),
        aventure("gobelet-main", "Le gobelet sur la main", "Bras tendu, un gobelet plein posé sur la paume. Le dernier qui renverse son eau gagne.", duelOuCollectif, AGE_6_9, 180, GOBELETS),
        aventure("cigogne", "La cigogne", "Sur un pied, les bras en croix, les yeux fermés pour les plus grands. Le dernier qui pose le pied gagne.", duelOuCollectif, AGE_3_5, 120),
        aventure("parcours-combattant", "Le parcours du combattant", "Ramper sous une corde tendue bas, slalomer entre les plots, sauter dans les cerceaux, puis revenir. Le plus rapide gagne.", duelOuCollectif, AGE_6_9, 180, CORDE, PLOTS, CERCEAU),
        aventure("parcours-puzzle", "Le parcours et le puzzle", "Faire un aller-retour en courant pour rapporter une à une les pièces d'un puzzle simple (un dessin découpé en 6 morceaux), puis le reconstituer. Le premier qui finit gagne.", duelOuCollectif, AGE_3_5, 180),
        aventure("tresor-eponge", "Le trésor à l'éponge", "Remplir une bouteille avec l'eau d'un seau en la transportant avec une éponge. La première équipe qui atteint le trait gagne.", collectif, AGE_3_5, 240, SEAU, EPONGE, BOUTEILLES),
        aventure("guide-aveugle", "Le guide et l'aveugle", "Par deux : l'un a les yeux bandés et ramasse des objets posés au sol, l'autre le guide seulement à la voix. L'équipe qui ramasse le plus d'objets gagne.", collectif, AGE_6_9, 180, BANDEAU),
        aventure("chaine-balles", "La chaîne de balles", "En ligne, bras dans le dos, on fait passer la balle de main en main jusqu'au bout de la ligne, puis on revient. Si elle tombe, on repart du début. Deux équipes : la plus rapide gagne ; seul contre le chrono sinon.", collectif, AGE_6_9, 180, BALLON, minPlayers = 3),
        aventure("pinces-linge", "La pince à linge", "Avec une seule main, accroche le plus de pinces à linge possible sur une ficelle tendue, en 30 secondes. Le meilleur total gagne.", duelOuCollectif, AGE_3_5, 120, PINCES),
        aventure("planche-endurance", "L'épreuve de la planche", "Tous en position de gainage sur les avant-bras, le corps bien droit. Le dernier qui pose les genoux gagne.", duelOuCollectif, AGE_6_9, 180),
        aventure("radeau", "Le radeau", "Toute l'équipe traverse le jardin en restant sur deux serviettes : on avance la serviette libre devant soi, on monte dessus, et on recommence. Qui pose un pied dans l'herbe fait repartir l'équipe. Deux équipes : la plus rapide gagne.", collectif, AGE_6_9, 240, SERVIETTES),
        aventure("baton-tombe", "Le bâton qui tombe", "Tiens un bâton ou un balai debout, lâche-le, fais un tour sur toi-même et rattrape-le avant qu'il touche le sol. Celui qui réussit le plus de fois gagne.", duelOuCollectif, AGE_6_9, 120, BATON),
        aventure("billes-pieds", "Les billes aux pieds", "À faire à l'intérieur, pieds nus sur un tapis : ramasse les billes avec les orteils et dépose-les dans un bol. Le plus de billes en 1 minute gagne.", duelOuCollectif, AGE_6_9, 120, BILLES),
        aventure("tir-corde", "Le tir à la corde", "Deux équipes tirent chacune d'un côté de la corde, sur l'herbe. L'équipe qui fait passer le milieu de la corde dans son camp gagne. On ne s'enroule jamais la corde autour de la main et on ne lâche pas d'un coup.", collectif, AGE_6_9, 120, GROSSE_CORDE, minPlayers = 4),
    )

    val base: List<Exercise> = exercises + games + adventures
}

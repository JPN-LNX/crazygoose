# Zoé, la mascotte

Zoé est l'oie survoltée de Crazy Goose. Ce dossier contient les dessins sources, en SVG, d'où viennent les images de l'application.

| Fichier | Utilisé pour |
| --- | --- |
| `humeur-prete.svg` | Accueil, cases normales, avant un défi |
| `humeur-essoufflee.svg` | Pause eau |
| `humeur-boudeuse.svg` | Prison et Recul |
| `humeur-fiere.svg` | Quand le joueur a un bouclier, ou s'en sert |
| `humeur-victoire.svg` | Fin de partie |
| `icone-premier-plan.svg` | Premier plan de l'icône d'application (le fond vert fluo `#C6FF1A` est dans `app/src/main/res/values/colors.xml`) |

Le choix de l'humeur selon la case se fait dans `app/src/main/java/com/jpn/crazygoose/ui/Mascot.kt`, fonction `humeurPour`.

## Retoucher un dessin

1. Modifiez le SVG (Inkscape, Figma, ou à la main). Restez sur des formes simples : `path`, `circle`, `ellipse`, `rect`, groupes `g` avec `translate`, `scale` ou `rotate`, couleurs `#RRGGBB` et opacité. Pas de texte, de dégradé ni de filtre : Android ne les affiche pas dans ses images vectorielles.
2. Depuis la racine du dépôt, lancez `sh design/mascotte/outils/generer.sh` (Python 3 suffit).
3. Les fichiers `app/src/main/res/drawable/zoe_*.xml` et `ic_launcher_foreground.xml` sont régénérés. Ne les modifiez pas à la main.

Pour l'icône, gardez l'essentiel (tête, bandeau, yeux) dans le cercle central de 66 unités sur 108 : selon le téléphone, Android découpe l'icône en rond, en carré arrondi ou en goutte.

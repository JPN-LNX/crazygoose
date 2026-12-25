#!/bin/sh
# Régénère les images Android de Zoé et les pictos des cases à partir des SVG de design/mascotte et design/cases.
# À lancer depuis la racine du dépôt après avoir retouché un SVG : sh design/mascotte/outils/generer.sh
set -e
dir=design/mascotte
res=app/src/main/res/drawable
for humeur in prete essoufflee boudeuse fiere victoire; do
    python3 "$dir/outils/svg_vers_vector.py" "$dir/humeur-$humeur.svg" "$res/zoe_$humeur.xml"
done
python3 "$dir/outils/svg_vers_vector.py" "$dir/icone-premier-plan.svg" "$res/ic_launcher_foreground.xml"
for svg in design/cases/*.svg; do
    python3 "$dir/outils/svg_vers_vector.py" "$svg" "$res/case_$(basename "$svg" .svg).xml"
done
echo "Images de Zoé et des cases régénérées dans $res"

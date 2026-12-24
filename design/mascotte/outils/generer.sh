#!/bin/sh
# Régénère les images Android de Zoé à partir des SVG de design/mascotte.
# À lancer depuis la racine du dépôt après avoir retouché un SVG : sh design/mascotte/outils/generer.sh
set -e
dir=design/mascotte
res=app/src/main/res/drawable
for humeur in prete essoufflee boudeuse fiere victoire; do
    python3 "$dir/outils/svg_vers_vector.py" "$dir/humeur-$humeur.svg" "$res/zoe_$humeur.xml"
done
python3 "$dir/outils/svg_vers_vector.py" "$dir/icone-premier-plan.svg" "$res/ic_launcher_foreground.xml"
echo "Images de Zoé régénérées dans $res"

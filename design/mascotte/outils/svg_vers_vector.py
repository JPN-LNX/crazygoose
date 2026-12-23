#!/usr/bin/env python3
"""Convertit les SVG de la mascotte en VectorDrawable Android.

Usage : python3 svg_vers_vector.py source.svg destination.xml

Le convertisseur ne gère que ce que les dessins de Zoé utilisent : path, circle, ellipse, rect,
groupes g avec transform (translate, scale, rotate), svg imbriqué non, couleurs en #RRGGBB,
opacity, fill-opacity et stroke-opacity, et les attributs de trait hérités du groupe.
"""
import re
import sys
import xml.etree.ElementTree as ET

INHERITED = ("fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "fill-opacity", "stroke-opacity")


def local(tag):
    return tag.split("}")[-1]


def color(value, alpha):
    if value is None or value == "none":
        return None
    value = value.strip()
    if not re.fullmatch(r"#[0-9A-Fa-f]{6}", value):
        raise ValueError(f"couleur non gérée : {value}")
    a = max(0, min(255, round(alpha * 255)))
    return f"#{a:02X}{value[1:].upper()}"


def num(v):
    return f"{float(v):g}"


def shape_path(el):
    tag = local(el.tag)
    g = lambda k, d=0.0: float(el.get(k, d))
    if tag == "path":
        return el.get("d")
    if tag == "circle":
        cx, cy, r = g("cx"), g("cy"), g("r")
        return f"M{num(cx - r)} {num(cy)}a{num(r)} {num(r)} 0 1 0 {num(2 * r)} 0a{num(r)} {num(r)} 0 1 0 {num(-2 * r)} 0Z"
    if tag == "ellipse":
        cx, cy, rx, ry = g("cx"), g("cy"), g("rx"), g("ry")
        return f"M{num(cx - rx)} {num(cy)}a{num(rx)} {num(ry)} 0 1 0 {num(2 * rx)} 0a{num(rx)} {num(ry)} 0 1 0 {num(-2 * rx)} 0Z"
    if tag == "rect":
        x, y, w, h = g("x"), g("y"), g("width"), g("height")
        r = min(g("rx", el.get("ry", 0)), w / 2, h / 2)
        if r <= 0:
            return f"M{num(x)} {num(y)}h{num(w)}v{num(h)}h{num(-w)}Z"
        return (f"M{num(x + r)} {num(y)}h{num(w - 2 * r)}a{num(r)} {num(r)} 0 0 1 {num(r)} {num(r)}"
                f"v{num(h - 2 * r)}a{num(r)} {num(r)} 0 0 1 {num(-r)} {num(r)}h{num(-(w - 2 * r))}"
                f"a{num(r)} {num(r)} 0 0 1 {num(-r)} {num(-r)}v{num(-(h - 2 * r))}a{num(r)} {num(r)} 0 0 1 {num(r)} {num(-r)}Z")
    return None


def transform_attrs(value):
    """Renvoie une liste de groupes (attributs) à imbriquer, du plus extérieur au plus intérieur."""
    groups = []
    for name, args in re.findall(r"(\w+)\(([^)]*)\)", value or ""):
        a = [float(x) for x in re.split(r"[ ,]+", args.strip()) if x]
        if name == "translate":
            groups.append({"android:translateX": num(a[0]), "android:translateY": num(a[1] if len(a) > 1 else 0)})
        elif name == "scale":
            groups.append({"android:scaleX": num(a[0]), "android:scaleY": num(a[1] if len(a) > 1 else a[0])})
        elif name == "rotate":
            attrs = {"android:rotation": num(a[0])}
            if len(a) == 3:
                attrs.update({"android:pivotX": num(a[1]), "android:pivotY": num(a[2])})
            groups.append(attrs)
        else:
            raise ValueError(f"transform non géré : {name}")
    return groups


def convert(el, style, opacity, out, indent):
    style = dict(style)
    for k in INHERITED:
        if el.get(k) is not None:
            style[k] = el.get(k)
    opacity *= float(el.get("opacity", 1))
    groups = transform_attrs(el.get("transform"))
    for attrs in groups:
        out.append(" " * indent + "<group " + " ".join(f'{k}="{v}"' for k, v in attrs.items()) + ">")
        indent += 4
    tag = local(el.tag)
    if tag == "g":
        for child in el:
            convert(child, style, opacity, out, indent)
    else:
        d = shape_path(el)
        if d is None:
            raise ValueError(f"élément non géré : {tag}")
        fill = color(style.get("fill", "#000000"), opacity * float(style.get("fill-opacity", 1)))
        stroke = color(style.get("stroke"), opacity * float(style.get("stroke-opacity", 1)))
        attrs = []
        if fill:
            attrs.append(f'android:fillColor="{fill}"')
        if stroke:
            attrs += [f'android:strokeColor="{stroke}"', f'android:strokeWidth="{num(style.get("stroke-width", 1))}"']
            cap = style.get("stroke-linecap")
            join = style.get("stroke-linejoin")
            if cap:
                attrs.append(f'android:strokeLineCap="{cap}"')
            if join:
                attrs.append(f'android:strokeLineJoin="{join}"')
        d = " ".join(d.split())
        pad = " " * (indent + 4)
        out.append(" " * indent + "<path\n" + "".join(f"{pad}{a}\n" for a in attrs) + f'{pad}android:pathData="{d}" />')
    for _ in groups:
        indent -= 4
        out.append(" " * indent + "</group>")


def main(src, dst):
    root = ET.parse(src).getroot()
    vx, vy, vw, vh = (float(x) for x in root.get("viewBox").split())
    out = []
    indent = 4
    shift = vx != 0 or vy != 0
    if shift:
        out.append(f'    <group android:translateX="{num(-vx)}" android:translateY="{num(-vy)}">')
        indent = 8
    for child in root:
        convert(child, {}, 1.0, out, indent)
    if shift:
        out.append("    </group>")
    # Taille par défaut sur l'écran : 160 dp au plus, l'écran la redimensionne de toute façon.
    k = min(1.0, 160 / max(vw, vh))
    head = ('<?xml version="1.0" encoding="utf-8"?>\n'
            f"<!-- Généré depuis design/mascotte/{src.split('/')[-1]} : modifiez le SVG puis relancez design/mascotte/outils/generer.sh -->\n"
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="{num(round(vw * k))}dp"\n    android:height="{num(round(vh * k))}dp"\n'
            f'    android:viewportWidth="{num(vw)}"\n    android:viewportHeight="{num(vh)}">\n')
    with open(dst, "w", encoding="utf-8") as f:
        f.write(head + "\n".join(out) + "\n</vector>\n")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])

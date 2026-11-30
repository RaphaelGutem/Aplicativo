"""Rasteriza o vetor do launcher. Requer Python e Pillow, apenas na geração.

Uso da raiz: python docs/branding/gerar_icones.py
Fonte da geometria: res/drawable/ic_launcher_foreground.xml.
"""
from pathlib import Path
import re
import xml.etree.ElementTree as ET
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
ANDROID = "{http://schemas.android.com/apk/res/android}"
COLORS = {item.attrib["name"]: item.text for item in ET.parse(RES / "values/branding.xml").getroot()}


def color(value):
    if value.startswith("@color/"):
        value = COLORS[value.split("/")[1]]
    if len(value) == 9:  # Android #AARRGGBB -> Pillow RGBA.
        return (*bytes.fromhex(value[3:]), int(value[1:3], 16))
    return (*bytes.fromhex(value[1:]), 255)


def points(data):
    """Subset usado pelo vetor: coordenadas absolutas M/L/C/Z."""
    tokens = re.findall(r"[A-Za-z]|[-+]?(?:\d*\.\d+|\d+)", data)
    output = []
    index = 0
    while index < len(tokens):
        command = tokens[index]
        index += 1
        if command in ("M", "L"):
            output.append(tuple(float(x) for x in tokens[index:index + 2]))
            index += 2
        elif command == "C":
            x0, y0 = output[-1]
            x1, y1, x2, y2, x3, y3 = map(float, tokens[index:index + 6])
            for step in range(1, 33):
                t = step / 32
                u = 1 - t
                output.append((u**3*x0 + 3*u*u*t*x1 + 3*u*t*t*x2 + t**3*x3,
                               u**3*y0 + 3*u*u*t*y1 + 3*u*t*t*y2 + t**3*y3))
            index += 6
        elif command == "Z":
            output.append(output[0])
        else:
            raise ValueError(f"Comando não suportado: {command}")
    return output


def render(size, rounded):
    scale = size * 8 / 72  # Recorte central de 72dp do plano adaptativo de 108dp.
    canvas = Image.new("RGBA", (size * 8, size * 8), (0, 0, 0, 0))
    draw = ImageDraw.Draw(canvas)
    bounds = (0, 0, canvas.width - 1, canvas.height - 1)
    background = color("@color/voz_civic_green")
    if rounded:
        draw.ellipse(bounds, fill=background)
    else:
        draw.rounded_rectangle(bounds, radius=size * 8 / 4, fill=background)
    for path in ET.parse(RES / "drawable/ic_launcher_foreground.xml").getroot():
        coordinates = [((x - 18) * scale, (y - 18) * scale) for x, y in points(path.attrib[ANDROID + "pathData"])]
        fill = color(path.attrib[ANDROID + "fillColor"])
        if fill[3]:
            draw.polygon(coordinates, fill=fill)
        if ANDROID + "strokeColor" in path.attrib:
            stroke = color(path.attrib[ANDROID + "strokeColor"])
            width = float(path.attrib[ANDROID + "strokeWidth"]) * scale
            draw.line(coordinates, fill=stroke, width=round(width), joint="curve")
            for x, y in (coordinates[0], coordinates[-1]):
                r = width / 2
                draw.ellipse((x-r, y-r, x+r, y+r), fill=stroke)
    return canvas.resize((size, size), Image.Resampling.LANCZOS)


if __name__ == "__main__":
    for density, size in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        for rounded in (False, True):
            suffix = "_round" if rounded else ""
            destination = RES / f"mipmap-{density}/ic_launcher{suffix}.webp"
            render(size, rounded).save(destination, "WEBP", lossless=True)
            print(f"{destination.relative_to(ROOT)}: {size}x{size}")

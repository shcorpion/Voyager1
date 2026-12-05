#!/usr/bin/env python3
"""Рендер store-ассетов (иконка 512 и feature graphic 1024x500) из векторных drawable.

Запуск: python tools/render_store_assets.py
Результат складывается в store/.
"""

import math
import re
from pathlib import Path
from xml.etree import ElementTree as ET

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DRAWABLE = ROOT / "app" / "src" / "main" / "res" / "drawable"
STORE = ROOT / "store"

ANDROID = "{http://schemas.android.com/apk/res/android}"
TOKEN = re.compile(r"[MmLlHhVvCcSsQqTtAaZz]|[-+]?(?:\d+\.\d*|\.\d+|\d+)(?:[eE][-+]?\d+)?")
COMMANDS = set("MmLlHhVvCcSsQqTtAaZz")


def _bezier2(p0, p1, p2, steps=24):
    points = []
    for i in range(1, steps + 1):
        t = i / steps
        mt = 1 - t
        x = mt * mt * p0[0] + 2 * mt * t * p1[0] + t * t * p2[0]
        y = mt * mt * p0[1] + 2 * mt * t * p1[1] + t * t * p2[1]
        points.append((x, y))
    return points


def _bezier3(p0, p1, p2, p3, steps=32):
    points = []
    for i in range(1, steps + 1):
        t = i / steps
        mt = 1 - t
        x = mt**3 * p0[0] + 3 * mt * mt * t * p1[0] + 3 * mt * t * t * p2[0] + t**3 * p3[0]
        y = mt**3 * p0[1] + 3 * mt * mt * t * p1[1] + 3 * mt * t * t * p2[1] + t**3 * p3[1]
        points.append((x, y))
    return points


def _arc(p0, p1, rx, ry, rotation, large_arc, sweep, steps=72):
    rx, ry = abs(rx), abs(ry)
    if rx == 0 or ry == 0:
        return [p1]
    phi = math.radians(rotation)
    cos_phi, sin_phi = math.cos(phi), math.sin(phi)
    dx, dy = (p0[0] - p1[0]) / 2, (p0[1] - p1[1]) / 2
    x1p = cos_phi * dx + sin_phi * dy
    y1p = -sin_phi * dx + cos_phi * dy

    scale = x1p * x1p / (rx * rx) + y1p * y1p / (ry * ry)
    if scale > 1:
        rx *= math.sqrt(scale)
        ry *= math.sqrt(scale)

    numerator = rx * rx * ry * ry - rx * rx * y1p * y1p - ry * ry * x1p * x1p
    denominator = rx * rx * y1p * y1p + ry * ry * x1p * x1p
    coef = math.sqrt(max(0.0, numerator / denominator)) if denominator else 0.0
    if bool(large_arc) == bool(sweep):
        coef = -coef
    cxp = coef * rx * y1p / ry
    cyp = -coef * ry * x1p / rx

    cx = cos_phi * cxp - sin_phi * cyp + (p0[0] + p1[0]) / 2
    cy = sin_phi * cxp + cos_phi * cyp + (p0[1] + p1[1]) / 2

    def angle(ux, uy, vx, vy):
        det = ux * vy - uy * vx
        dot = ux * vx + uy * vy
        return math.atan2(det, dot)

    theta1 = angle(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry)
    delta = angle(
        (x1p - cxp) / rx,
        (y1p - cyp) / ry,
        (-x1p - cxp) / rx,
        (-y1p - cyp) / ry,
    )
    if not sweep and delta > 0:
        delta -= 2 * math.pi
    elif sweep and delta < 0:
        delta += 2 * math.pi

    points = []
    for i in range(1, steps + 1):
        t = theta1 + delta * i / steps
        x = cos_phi * rx * math.cos(t) - sin_phi * ry * math.sin(t) + cx
        y = sin_phi * rx * math.cos(t) + cos_phi * ry * math.sin(t) + cy
        points.append((x, y))
    return points


def parse_path(data):
    """Возвращает список подпутей (списки точек) для pathData из vector drawable."""
    tokens = TOKEN.findall(data)
    subpaths = []
    current = []
    x = y = 0.0
    start_x = start_y = 0.0
    command = None
    index = 0

    def read():
        nonlocal index
        value = float(tokens[index])
        index += 1
        return value

    while index < len(tokens):
        token = tokens[index]
        if token in COMMANDS:
            command = token
            index += 1
            if command in "Zz":
                if current:
                    current.append((start_x, start_y))
                    subpaths.append(current)
                    current = []
                x, y = start_x, start_y
                command = None
                continue

        if command is None:
            raise ValueError("pathData без команды")

        if command in "Mm":
            nx, ny = read(), read()
            if command == "m":
                nx += x
                ny += y
            if current:
                subpaths.append(current)
            current = [(nx, ny)]
            x, y = nx, ny
            start_x, start_y = nx, ny
            command = "L" if command == "M" else "l"
        elif command in "Ll":
            nx, ny = read(), read()
            if command == "l":
                nx += x
                ny += y
            current.append((nx, ny))
            x, y = nx, ny
        elif command in "Hh":
            nx = read()
            if command == "h":
                nx += x
            current.append((nx, y))
            x = nx
        elif command in "Vv":
            ny = read()
            if command == "v":
                ny += y
            current.append((x, ny))
            y = ny
        elif command in "Cc":
            x1, y1, x2, y2, nx, ny = read(), read(), read(), read(), read(), read()
            if command == "c":
                x1 += x
                y1 += y
                x2 += x
                y2 += y
                nx += x
                ny += y
            current.extend(_bezier3((x, y), (x1, y1), (x2, y2), (nx, ny)))
            x, y = nx, ny
        elif command in "Qq":
            x1, y1, nx, ny = read(), read(), read(), read()
            if command == "q":
                x1 += x
                y1 += y
                nx += x
                ny += y
            current.extend(_bezier2((x, y), (x1, y1), (nx, ny)))
            x, y = nx, ny
        elif command in "Aa":
            rx, ry, rotation, large, sweep = read(), read(), read(), read(), read()
            nx, ny = read(), read()
            if command == "a":
                nx += x
                ny += y
            current.extend(_arc((x, y), (nx, ny), rx, ry, rotation, large, sweep))
            x, y = nx, ny
        else:
            raise ValueError(f"неизвестная команда: {command}")

    if current:
        subpaths.append(current)
    return subpaths


def parse_color(value, extra_alpha=1.0):
    if not value:
        return None
    value = value.lstrip("#")
    if len(value) == 6:
        alpha = 255
        red, green, blue = (int(value[i : i + 2], 16) for i in (0, 2, 4))
    elif len(value) == 8:
        alpha, red, green, blue = (int(value[i : i + 2], 16) for i in (0, 2, 4, 6))
    else:
        raise ValueError(f"неизвестный формат цвета: {value}")
    alpha = max(0, min(255, int(round(alpha * extra_alpha))))
    return red, green, blue, alpha


def _paint(base, mask, rgba):
    layer = Image.new("RGBA", base.size, (rgba[0], rgba[1], rgba[2], 0))
    layer.putalpha(mask.point(lambda value: value * rgba[3] // 255))
    base.alpha_composite(layer)


def draw_path(base, subpaths, fill, stroke, stroke_width):
    if fill and fill[3] > 0:
        mask = Image.new("L", base.size, 0)
        draw = ImageDraw.Draw(mask)
        for subpath in subpaths:
            if len(subpath) >= 3:
                draw.polygon(subpath, fill=255)
        _paint(base, mask, fill)

    if stroke and stroke[3] > 0 and stroke_width > 0:
        mask = Image.new("L", base.size, 0)
        draw = ImageDraw.Draw(mask)
        radius = stroke_width / 2
        width = max(1, int(round(stroke_width)))
        for subpath in subpaths:
            if len(subpath) < 2:
                continue
            draw.line(subpath, fill=255, width=width, joint="curve")
            for point in (subpath[0], subpath[-1]):
                draw.ellipse(
                    [point[0] - radius, point[1] - radius, point[0] + radius, point[1] + radius],
                    fill=255,
                )
        _paint(base, mask, stroke)


def render_foreground(size, viewport=108.0):
    scale = size / viewport
    root = ET.parse(DRAWABLE / "ic_launcher_foreground.xml").getroot()
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    for path in root.findall("path"):
        data = path.get(ANDROID + "pathData")
        if not data:
            continue
        subpaths = [[(px * scale, py * scale) for px, py in sub] for sub in parse_path(data)]
        fill = parse_color(path.get(ANDROID + "fillColor"), float(path.get(ANDROID + "fillAlpha", "1")))
        stroke = parse_color(path.get(ANDROID + "strokeColor"), float(path.get(ANDROID + "strokeAlpha", "1")))
        width = float(path.get(ANDROID + "strokeWidth", "0")) * scale
        draw_path(canvas, subpaths, fill, stroke, width)
    return canvas


def radial_background(size, center, radius, start, end):
    height = width = size
    yy, xx = np.mgrid[0:height, 0:width]
    distance = np.sqrt((xx - center[0]) ** 2 + (yy - center[1]) ** 2)
    t = np.clip(distance / radius, 0, 1)[..., None]
    start_color = np.array(start, dtype=np.float32)
    end_color = np.array(end, dtype=np.float32)
    rgb = start_color + (end_color - start_color) * t
    alpha = np.full((height, width, 1), 255, dtype=np.float32)
    return Image.fromarray(np.dstack([rgb, alpha]).astype(np.uint8), "RGBA")


def build_icon(size=512, supersample=3):
    canvas_size = size * supersample
    icon = radial_background(
        canvas_size,
        center=(54 / 108 * canvas_size, 48 / 108 * canvas_size),
        radius=76 / 108 * canvas_size,
        start=(32, 44, 70),
        end=(11, 17, 32),
    )
    icon.alpha_composite(render_foreground(canvas_size))
    return icon.resize((size, size), Image.LANCZOS)


def font(path, size):
    return ImageFont.truetype(str(Path("C:/Windows/Fonts") / path), size)


def draw_tracked(draw, xy, text, typeface, fill, tracking=0.0):
    x, y = xy
    for char in text:
        draw.text((x, y), char, font=typeface, fill=fill)
        x += draw.textlength(char, font=typeface) + tracking
    return x


FEATURE_TEXTS = {
    "en": {
        "label": "LITTLE WANDERER",
        "title": "Voyager 1",
        "line1": "Alone in space.",
        "line2": "But not forgotten.",
        "body1": "Distance, speed and signal time",
        "body2": "of the farthest human-made object",
        "note": "25,927 billion km from Earth  ·  24 h signal",
    },
    "ru": {
        "label": "МАЛЕНЬКИЙ СТРАННИК",
        "title": "Voyager 1",
        "line1": "Один в космосе.",
        "line2": "Но не забытый.",
        "body1": "Расстояние, скорость и время сигнала",
        "body2": "самого далёкого рукотворного объекта",
        "note": "25,927 млрд км от Земли  ·  сигнал 24 ч",
    },
}


def build_feature_graphic(language="en", width=1024, height=500, supersample=2):
    texts = FEATURE_TEXTS[language]
    canvas_w, canvas_h = width * supersample, height * supersample
    background = radial_background(
        canvas_w,
        center=(canvas_w * 0.68, canvas_h * 0.46),
        radius=canvas_w * 0.62,
        start=(26, 34, 56),
        end=(9, 14, 26),
    )
    background = background.crop((0, 0, canvas_w, canvas_h))
    base = background.resize((width, height), Image.LANCZOS)

    rng = np.random.default_rng(20261205)
    stars = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(stars)
    for _ in range(170):
        x = rng.uniform(0, width)
        y = rng.uniform(0, height)
        radius = rng.uniform(0.4, 1.7)
        alpha = int(rng.uniform(25, 170))
        color = (165, 229, 206, alpha) if rng.random() < 0.2 else (247, 243, 232, alpha)
        draw.ellipse([x - radius, y - radius, x + radius, y + radius], fill=color)
    base.alpha_composite(stars)

    probe = render_foreground(int(470 * supersample))
    probe = probe.resize((470, 470), Image.LANCZOS)
    base.alpha_composite(probe, (width - 470 - 40, 15))

    draw = ImageDraw.Draw(base)
    title_font = font("segoeuib.ttf", 62)
    accent_font = font("segoeuib.ttf", 26)
    label_font = font("segoeuib.ttf", 17)
    body_font = font("segoeui.ttf", 24)
    small_font = font("segoeui.ttf", 20)

    left = 70
    draw_tracked(draw, (left, 96), texts["label"], label_font, (146, 156, 175), tracking=3.4)
    draw.text((left - 3, 128), texts["title"], font=title_font, fill=(247, 243, 232))
    draw.text((left, 214), texts["line1"], font=accent_font, fill=(247, 243, 232))
    draw.text((left, 248), texts["line2"], font=accent_font, fill=(165, 229, 206))
    draw.text((left, 306), texts["body1"], font=body_font, fill=(146, 156, 175))
    draw.text((left, 342), texts["body2"], font=body_font, fill=(146, 156, 175))
    draw.text((left, 394), texts["note"], font=small_font, fill=(243, 199, 119))

    return base


def main():
    STORE.mkdir(parents=True, exist_ok=True)
    icon = build_icon()
    icon.save(STORE / "icon-512.png")
    feature_en = build_feature_graphic("en")
    feature_en.convert("RGB").save(STORE / "feature-graphic-1024x500.png")
    feature_ru = build_feature_graphic("ru")
    feature_ru.convert("RGB").save(STORE / "feature-graphic-1024x500-ru.png")
    print("store/icon-512.png", icon.size)
    print("store/feature-graphic-1024x500.png", feature_en.size)
    print("store/feature-graphic-1024x500-ru.png", feature_ru.size)


if __name__ == "__main__":
    main()

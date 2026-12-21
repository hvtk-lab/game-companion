#!/usr/bin/env python3
"""Render annotated Workshop/guide screenshots from raw/ + style.json + annotations.json."""

import json
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

BASE_DIR = Path(__file__).resolve().parent


def load_json(name: str):
    with (BASE_DIR / name).open("r", encoding="utf-8") as f:
        return json.load(f)


def draw_arrow(
    draw: ImageDraw.ImageDraw,
    start: tuple[int, int],
    end: tuple[int, int],
    color: tuple[int, int, int, int],
    width: int,
    head_len: int,
    head_w: int,
) -> None:
    sx, sy = start
    ex, ey = end
    dx, dy = ex - sx, ey - sy
    length = math.hypot(dx, dy)
    if length == 0:
        return
    ux, uy = dx / length, dy / length
    shaft_end = (ex - ux * (head_len - 2), ey - uy * (head_len - 2))
    draw.line([start, shaft_end], fill=color, width=width)
    px, py = -uy, ux
    p1 = (ex - ux * head_len + px * (head_w / 2), ey - uy * head_len + py * (head_w / 2))
    p2 = (ex - ux * head_len - px * (head_w / 2), ey - uy * head_len - py * (head_w / 2))
    draw.polygon([(ex, ey), p1, p2], fill=color)


def draw_callout(
    draw: ImageDraw.ImageDraw,
    box_x: int,
    box_y: int,
    box_w: int,
    title: str,
    body: str,
    font_title: ImageFont.FreeTypeFont,
    font_body: ImageFont.FreeTypeFont,
    style: dict,
) -> None:
    colors = style["colors"]
    layout = style["layout"]
    accent = tuple(colors["accent"])
    box_bg = tuple(colors["boxBackground"])
    body_text = tuple(colors["bodyText"])
    pad_x = layout["paddingX"]
    pad_y = layout["paddingY"]
    border_w = layout["borderWidth"]
    title_gap = layout["titleGap"]
    line_gap = layout["lineGap"]
    body_size = style["fonts"]["bodySize"]

    max_text_w = box_w - 2 * pad_x
    lines = []
    cur = ""
    for word in body.split():
        test = f"{cur} {word}".strip()
        bbox = draw.textbbox((0, 0), test, font=font_body)
        if bbox[2] - bbox[0] <= max_text_w:
            cur = test
        else:
            if cur:
                lines.append(cur)
            cur = word
    if cur:
        lines.append(cur)

    t_bbox = draw.textbbox((0, 0), title, font=font_title)
    t_h = t_bbox[3] - t_bbox[1]

    b_line_h = body_size + 6
    total_h = pad_y * 2 + t_h + title_gap + len(lines) * b_line_h + max(0, len(lines) - 1) * (line_gap - 4)

    x1, y1, x2, y2 = box_x, box_y, box_x + box_w, box_y + total_h
    draw.rectangle([x1, y1, x2, y2], fill=box_bg, outline=accent, width=border_w)

    ty = y1 + pad_y - t_bbox[1]
    draw.text((x1 + pad_x, ty), title, font=font_title, fill=accent)

    cy = y1 + pad_y + t_h + title_gap
    for line in lines:
        draw.text((x1 + pad_x, cy), line, font=font_body, fill=body_text)
        cy += b_line_h + (line_gap - 4)


def main() -> None:
    style = load_json("style.json")
    annotations = load_json("annotations.json")

    raw_dir = (BASE_DIR / style["rawDir"]).resolve()
    out_dir = (BASE_DIR / style["outputDir"]).resolve()
    out_dir.mkdir(parents=True, exist_ok=True)

    fonts = style["fonts"]
    layout = style["layout"]
    accent = tuple(style["colors"]["accent"])
    font_title = ImageFont.truetype(fonts["bold"], fonts["titleSize"])
    font_body = ImageFont.truetype(fonts["regular"], fonts["bodySize"])

    for spec in annotations:
        fname = spec["file"]
        src = raw_dir / fname
        if not src.exists():
            raise FileNotFoundError(f"Missing raw image: {src}")

        base = Image.open(src).convert("RGBA")
        overlay = Image.new("RGBA", base.size, (0, 0, 0, 0))
        draw = ImageDraw.Draw(overlay)

        draw.rectangle(tuple(spec["hl"]), outline=accent, width=layout["borderWidth"])
        bx, by, bw = spec["box"]
        draw_callout(draw, bx, by, bw, spec["title"], spec["body"], font_title, font_body, style)
        draw_arrow(
            draw,
            tuple(spec["arrow"][0]),
            tuple(spec["arrow"][1]),
            accent,
            width=layout["borderWidth"],
            head_len=layout["arrowHeadLength"],
            head_w=layout["arrowHeadWidth"],
        )

        out = Image.alpha_composite(base, overlay).convert("RGB")
        out.save(out_dir / fname, format="PNG")
        print(f"Annotated {fname} -> {out_dir}")


if __name__ == "__main__":
    main()

# -*- coding: utf-8 -*-
"""裁剪页面截图底部的空白区域，便于在报告中紧凑排版。"""

import os

from PIL import Image

SRC = r"D:\deepseek工作区\campus-lost-found\docs\shots"
DST = os.path.join(SRC, "cropped")
BG = (244, 247, 251)
TOL = 6

os.makedirs(DST, exist_ok=True)


def row_has_content(pixels, y, width):
    for x in range(280, width, 3):
        r, g, b = pixels[x, y]
        if abs(r - BG[0]) > TOL or abs(g - BG[1]) > TOL or abs(b - BG[2]) > TOL:
            return True
    return False


for name in sorted(os.listdir(SRC)):
    if not name.lower().endswith(".png"):
        continue
    path = os.path.join(SRC, name)
    image = Image.open(path).convert("RGB")
    width, height = image.size
    pixels = image.load()

    bottom = height - 1
    while bottom > 200 and not row_has_content(pixels, bottom, width):
        bottom -= 1
    bottom = min(height, bottom + 46)
    cropped = image.crop((0, 0, width, bottom))
    out = os.path.join(DST, name)
    cropped.save(out, optimize=True)
    print(f"{name}: {width}x{height} -> {cropped.size[0]}x{cropped.size[1]}")

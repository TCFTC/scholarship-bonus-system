#!/usr/bin/env python3
"""生成毕业设计演示用贫困证明样张（虚构数据，仅供系统演示）。"""
from PIL import Image, ImageDraw, ImageFont
import os

OUT = os.path.join(os.path.dirname(__file__), "..", "upload", "demo_poverty_certificate_sunhaoran.jpg")

W, H = 1240, 1754  # A4 @ ~150dpi
img = Image.new("RGB", (W, H), "#f8f6f0")
draw = ImageDraw.Draw(img)

# 边框
draw.rectangle([40, 40, W - 40, H - 40], outline="#8b0000", width=4)
draw.rectangle([50, 50, W - 50, H - 50], outline="#c9a227", width=2)

FONT = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
title_font = ImageFont.truetype(FONT, 56)
head_font = ImageFont.truetype(FONT, 40)
body_font = ImageFont.truetype(FONT, 34)
small_font = ImageFont.truetype(FONT, 28)
seal_font = ImageFont.truetype(FONT, 26)

draw = ImageDraw.Draw(img)

def center_text(y, text, font, fill="#1a1a1a"):
    bbox = draw.textbbox((0, 0), text, font=font)
    tw = bbox[2] - bbox[0]
    draw.text(((W - tw) // 2, y), text, font=font, fill=fill)

center_text(100, "贫 困 证 明", title_font, "#8b0000")
center_text(175, "（高等院校奖助学金申请用）", small_font, "#555")

lines = [
    "兹证明我校学生：",
    "",
    "姓    名：孙浩然",
    "性    别：男",
    "学    号：202201160103",
    "身份证号：43010220040315123X",
    "院    系：信息与通信工程学院",
    "班    级：2022级通信工程一班",
    "",
    "该生家庭人均年收入为人民币9800元，低于当地城乡居民",
    "最低生活保障标准。家庭主要收入来源为父母务农及零星务工，",
    "家庭经济困难。经村委会核实、乡镇人民政府审核，",
    "情况属实，同意认定为家庭经济困难学生，可用于办理",
    "国家助学金、国家励志奖学金等相关资助事项。",
    "",
    "特此证明。",
]

y = 260
for line in lines:
    draw.text((120, y), line, font=body_font, fill="#222")
    y += 48 if line else 24

# 公章区域
seal_x, seal_y = W - 340, H - 420
draw.ellipse([seal_x, seal_y, seal_x + 200, seal_y + 200], outline="#c41e3a", width=5)
# 公章内文（单行居中，避免 OCR 断行）
seal_lines = ["黎托街道", "办事处", "（公章）"]
for i, line in enumerate(seal_lines):
    bbox = draw.textbbox((0, 0), line, font=seal_font)
    tw = bbox[2] - bbox[0]
    draw.text((seal_x + 100 - tw // 2, seal_y + 45 + i * 38), line, font=seal_font, fill="#c41e3a")

draw.text((120, H - 280), "证明编号：PKZM20251108160103", font=small_font, fill="#444")
draw.text((120, H - 230), "签发单位：长沙市雨花区黎托街道办事处", font=small_font, fill="#444")
draw.text((120, H - 180), "签发日期：2025年11月08日", font=small_font, fill="#444")
draw.text((120, H - 120), "经办人：李某某    联系电话：0731-88886666", font=small_font, fill="#444")

os.makedirs(os.path.dirname(OUT), exist_ok=True)
img.save(OUT, "JPEG", quality=92, dpi=(150, 150))
print(OUT)

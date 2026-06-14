# -*- coding: utf-8 -*-
"""导出可独立打开的 ER 图（内嵌 base64，不依赖外部 PNG）"""
import base64
import os
import shutil
import subprocess

BASE = r"d:\奖助学金管理系统的设计与实现\springboot"
SRC = os.path.join(BASE, "ER-overview.png")
if not os.path.exists(SRC):
    SRC = os.path.join(BASE, "docs", "论文", "奖助学金系统ER图-简略总览.png")

with open(SRC, "rb") as f:
    b64 = base64.b64encode(f.read()).decode("ascii")

html = (
    '<!DOCTYPE html>\n<html lang="zh-CN">\n<head>\n'
    '  <meta charset="UTF-8">\n'
    '  <title>奖助学金系统 ER 图</title>\n'
    "  <style>\n"
    "    body { margin: 0; padding: 24px; font-family: 'Microsoft YaHei', sans-serif; background: #eee; }\n"
    "    .box { max-width: 1100px; margin: 0 auto; background: #fff; padding: 20px; border-radius: 8px; }\n"
    "    h1 { font-size: 18px; margin: 0 0 12px; }\n"
    "    img { width: 100%; height: auto; border: 1px solid #ddd; }\n"
    "    p { color: #666; font-size: 13px; }\n"
    "  </style>\n"
    "</head>\n<body>\n"
    '  <div class="box">\n'
    "    <h1>奖助学金管理系统 ER 图</h1>\n"
    "    <p>本页图片已内嵌，无需再打开 PNG 文件。</p>\n"
    f'    <img src="data:image/png;base64,{b64}" alt="ER 图">\n'
    "  </div>\n"
    "</body>\n</html>\n"
)

html_paths = [
    os.path.join(BASE, "ER图-独立打开.html"),
    os.path.join(os.path.expanduser("~"), "Desktop", "ER图.html"),
    os.path.join(os.path.expanduser("~"), "Documents", "ER图.html"),
]
for path in html_paths:
    with open(path, "w", encoding="utf-8") as f:
        f.write(html)
    print("HTML:", path, os.path.getsize(path))

for path in [
    os.path.join(os.path.expanduser("~"), "Desktop", "ER-overview.png"),
    os.path.join(os.path.expanduser("~"), "Documents", "ER-overview.png"),
]:
    shutil.copy2(SRC, path)
    print("PNG:", path, os.path.getsize(path))
if os.path.abspath(SRC) != os.path.abspath(os.path.join(BASE, "ER-overview.png")):
    shutil.copy2(SRC, os.path.join(BASE, "ER-overview.png"))
    print("PNG:", os.path.join(BASE, "ER-overview.png"))

subprocess.Popen(["cmd", "/c", "start", "", html_paths[1]], shell=False)
print("已尝试打开桌面 ER图.html")

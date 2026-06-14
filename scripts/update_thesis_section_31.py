# -*- coding: utf-8 -*-
"""更新论文 3.1 节系统功能模块设计（改后-唐乘风*.docx）"""
from pathlib import Path
import zipfile
import re
import shutil
import sys

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
MD_PATH = DOCS / "论文" / "3.1-系统功能模块设计.md"


def find_docx() -> Path:
    files = [
        p for p in DOCS.glob("*.docx")
        if not p.name.startswith("~$") and "bak" not in p.name.lower()
    ]
    for p in files:
        if "改后" in p.name or "唐乘风" in p.name:
            return p
    if not files:
        raise FileNotFoundError("docs 目录下未找到 .docx 论文文件")
    return sorted(files, key=lambda p: p.stat().st_mtime, reverse=True)[0]


def load_section_31() -> str:
    lines = []
    started = False
    for raw in MD_PATH.read_text(encoding="utf-8").splitlines():
        if raw.startswith("## 3.1 "):
            started = True
        if not started:
            continue
        if raw.startswith("## 附："):
            break
        if raw.startswith("---"):
            continue
        if raw.startswith(">") or raw.startswith("# "):
            continue
        if raw.startswith("## "):
            lines.append(raw.lstrip("#").strip())
            continue
        if raw.startswith("**图"):
            lines.append(raw.replace("*", ""))
            continue
        if raw.strip():
            lines.append(raw.strip())
    return "\n\n".join(lines)


def is_body_para(para: str, p_xml: str) -> bool:
    if "PAGEREF" in para:
        return False
    if "instrText" in p_xml and "TOC" in p_xml:
        return False
    return True


def escape_xml(s: str) -> str:
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def build_paragraphs_xml(section_text: str) -> str:
    blocks = []
    for block in section_text.strip().split("\n\n"):
        block = block.strip()
        if not block:
            continue
        for line in block.split("\n"):
            line = escape_xml(line)
            blocks.append(
                f'<w:p><w:r><w:rPr><w:rFonts w:ascii="宋体" w:hAnsi="宋体"/>'
                f'<w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr>'
                f'<w:t xml:space="preserve">{line}</w:t></w:r></w:p>'
            )
    return "".join(blocks)


def replace_in_xml(xml: str, section_text: str) -> tuple[str, bool]:
    parts = re.split(r"(</w:p>)", xml)
    new_parts = []
    in_section = False
    replaced = False

    for i in range(0, len(parts), 2):
        p_xml = parts[i] + (parts[i + 1] if i + 1 < len(parts) else "")
        ts = re.findall(r'<w:t[^>]*>([^<]*)</w:t>', p_xml)
        para = "".join(ts).strip()

        if not in_section and is_body_para(para, p_xml):
            if re.match(r"^3\.1\s*系统功能模块设计\s*$", para):
                in_section = True
                continue
            if re.match(r"^3\.1\.1\s*辅导员功能模块设计\s*$", para):
                in_section = True
                continue
            if para.startswith("3.1") and "该系统主要包括用户端和管理端" in para:
                in_section = True
                continue

        if in_section:
            if is_body_para(para, p_xml) and re.match(
                r"^3\.2\s*系统处理流程设计\s*$", para
            ):
                if not replaced:
                    new_parts.append(build_paragraphs_xml(section_text))
                    replaced = True
                in_section = False
                new_parts.append(p_xml)
                continue
            continue

        new_parts.append(p_xml)

    return "".join(new_parts), replaced


def main():
    if not MD_PATH.exists():
        print("ERROR: 缺少", MD_PATH)
        sys.exit(1)
    section = load_section_31()
    docx = find_docx()
    print("目标文件:", docx.name)
    backup = docx.with_suffix(".docx.bak31")
    shutil.copy2(docx, backup)
    print("已备份:", backup.name)

    with zipfile.ZipFile(docx, "r") as zin:
        xml = zin.read("word/document.xml").decode("utf-8")
        new_xml, ok = replace_in_xml(xml, section)
        if not ok:
            print("ERROR: 未定位 3.1 节正文，请关闭 Word 后重试，或手动粘贴 md 文件")
            sys.exit(1)
        tmp = docx.with_suffix(".tmp.docx")
        with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                data = zin.read(item.filename)
                if item.filename == "word/document.xml":
                    data = new_xml.encode("utf-8")
                zout.writestr(item, data)
        shutil.move(str(tmp), str(docx))
    print("已更新 3.1 节:", docx)


if __name__ == "__main__":
    main()

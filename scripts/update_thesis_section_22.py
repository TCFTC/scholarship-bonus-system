# -*- coding: utf-8 -*-
"""更新论文 2.2 节用例图描述（改后-唐乘风.docx）"""
from pathlib import Path
import zipfile
import re
import shutil
import sys

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"

def load_section_22() -> str:
    """从 docs/论文/2.2-系统功能性需求分析-用例图描述.md 读取扩写正文"""
    md_path = DOCS / "论文" / "2.2-系统功能性需求分析-用例图描述.md"
    lines = []
    started = False
    for raw in md_path.read_text(encoding="utf-8").splitlines():
        if raw.startswith("## 2.2 "):
            started = True
        if not started:
            continue
        if raw.startswith("---") or raw.startswith(">") or raw.startswith("# "):
            continue
        if raw.startswith("## "):
            title = raw.lstrip("#").strip()
            lines.append(title)
            continue
        if raw.startswith("**图"):
            lines.append(raw.replace("*", ""))
            continue
        if raw.strip():
            lines.append(raw.strip())
    return "\n\n".join(lines)


SECTION_22 = None  # 运行时由 load_section_22() 填充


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
    return files[0]


def extract_plain(xml: str) -> str:
    return re.sub(r"\s+", " ", re.sub(r"<[^>]+>", "", xml))


def is_body_para(para: str, p_xml: str) -> bool:
    """排除目录域（PAGEREF / TOC 域代码）中的标题行"""
    if "PAGEREF" in para:
        return False
    if "instrText" in p_xml and "TOC" in p_xml:
        return False
    return True


def replace_in_xml(xml: str) -> tuple[str, bool]:
    parts = re.split(r"(</w:p>)", xml)
    new_parts = []
    in_section = False
    replaced = False

    for i in range(0, len(parts), 2):
        p_xml = parts[i] + (parts[i + 1] if i + 1 < len(parts) else "")
        ts = re.findall(r"<w:t[^>]*>([^<]*)</w:t>", p_xml)
        para = "".join(ts).strip()

        if not in_section and is_body_para(para, p_xml):
            if re.match(r"^2\.2\s*系统功能性需求分析\s*$", para):
                in_section = True
                continue
            if re.match(r"^2\.2\.1\s*管理员用例分析\s*$", para):
                in_section = True
                continue
            if para.startswith("2.2") and "该系统的主要目的" in para:
                in_section = True
                continue

        if in_section:
            if is_body_para(para, p_xml) and re.match(
                r"^2\.3\s*系统操作时序分析\s*$", para
            ):
                if not replaced:
                    new_parts.append(build_paragraphs_xml(load_section_22()))
                    replaced = True
                in_section = False
                new_parts.append(p_xml)
                continue
            continue

        new_parts.append(p_xml)

    if not replaced:
        return xml, False
    return "".join(new_parts), True


def build_paragraphs_xml(section_text: str) -> str:
    """生成 Word 段落 XML（宋体、小四）"""
    blocks = []
    for block in section_text.strip().split("\n\n"):
        block = block.strip()
        if not block:
            continue
        lines = block.split("\n")
        for line in lines:
            line = escape_xml(line)
            blocks.append(
                f"<w:p><w:r><w:rPr><w:rFonts w:ascii=\"宋体\" w:hAnsi=\"宋体\"/>"
                f"<w:sz w:val=\"24\"/><w:szCs w:val=\"24\"/></w:rPr>"
                f"<w:t xml:space=\"preserve\">{line}</w:t></w:r></w:p>"
            )
    return "".join(blocks)


def escape_xml(s: str) -> str:
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def main():
    global SECTION_22
    SECTION_22 = load_section_22()
    docx = find_docx()
    print("目标文件:", docx.name)
    backup = docx.with_suffix(".docx.bak")
    shutil.copy2(docx, backup)
    print("已备份:", backup.name)

    with zipfile.ZipFile(docx, "r") as zin:
        xml = zin.read("word/document.xml").decode("utf-8")
        new_xml, ok = replace_in_xml(xml)
        if not ok:
            print("ERROR: 未在 docx 中定位 2.2 节，请手动粘贴 docs/论文/2.2-系统功能性需求分析-用例图描述.md")
            sys.exit(1)

        tmp = docx.with_suffix(".tmp.docx")
        with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                data = zin.read(item.filename)
                if item.filename == "word/document.xml":
                    data = new_xml.encode("utf-8")
                zout.writestr(item, data)
        shutil.move(str(tmp), str(docx))
    print("已更新 2.2 节:", docx)


if __name__ == "__main__":
    main()

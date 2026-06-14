# -*- coding: utf-8 -*-
"""
从 db/*.sql + Java 实体类生成完整数据库表设计 Excel。
列：字段名称、类型、长度、字段说明、主键、默认值
"""
import re
from pathlib import Path

try:
    from openpyxl import Workbook
    from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
    from openpyxl.utils import get_column_letter
except ImportError:
    import subprocess
    import sys
    subprocess.check_call([sys.executable, "-m", "pip", "install", "openpyxl", "-q"])
    from openpyxl import Workbook
    from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
    from openpyxl.utils import get_column_letter

ROOT = Path(__file__).resolve().parent.parent
DB_DIR = ROOT / "db"
ENTITY_DIR = ROOT / "src" / "main" / "java" / "com.yb" / "entity"
OUT_XLSX = ROOT / "docs" / "论文" / "数据库表设计.xlsx"
OUT_MD = ROOT / "docs" / "论文" / "数据库表设计.md"

HEADERS = ["序号", "字段名称", "类型", "长度", "字段说明", "主键", "默认值"]

SKIP_SQL = {
    "schema_dump.sql", "data_backup.sql", "03_seed_data.sql", "04_test_data_555555.sql",
    "05_front_data_555555.sql", "07_cleanup_garbled_and_counselor_sync.sql",
    "08_fix_systemnotice_banner.sql", "09_fix_garbled_question_marks.sql",
    "fix_project_category_by_id.sql", "fix_project_category_utf8.sql",
    "xxl_job_preset_tasks.sql",
}

TABLE_COMMENTS = {
    "department_info": "院系信息",
    "school_class": "班级",
    "student": "学生",
    "counselor": "辅导员",
    "academic_affairs": "教务",
    "users": "管理员",
    "token": "登录令牌",
    "business_info": "奖助学金项目",
    "application_info": "申请信息",
    "audit_log": "审核日志",
    "bonus_distribution": "奖金发放",
    "certificate_material": "AI证明材料审核",
    "review_vote": "评议投票",
    "vote_info": "投票信息",
    "evaluation_result": "评定结果",
    "review_discussion": "评议评论",
    "exam_score": "考试成绩",
    "comprehensive_ranking": "综合排名",
    "class_announcement": "班级公告",
    "disciplinary_record": "违纪记录",
    "screening_result": "智能筛查结果",
    "objection_info": "异议信息",
    "objection_process": "异议处理",
    "objection_chat": "异议申诉聊天",
    "systemnotice": "系统通知",
    "storeup": "收藏",
    "policy_document": "政策文档（RAG）",
    "chat_memory": "AI对话记忆",
    "config": "系统配置",
    "syslog": "系统日志",
    "sms_verification_code": "短信验证码",
    "email_config": "邮件配置",
}

TABLE_ORDER = list(TABLE_COMMENTS.keys())

# SQL 列名 -> 实体列名（合并时去重，保留实体侧说明）
COLUMN_ALIASES = {
    ("student", "mobile"): "phone",
    ("student", "credits"): "credit",
    ("student", "security_question"): "password_question",
    ("student", "security_answer"): "password_answer",
    ("users", "avatar"): "image",
    ("sms_verification_code", "mobile"): "phone",
    ("objection_info", "appeal_date"): "appeal_time",
    ("objection_info", "appeal_materials"): "appeal_material",
    ("objection_info", "review_comment"): "audit_reply",
    ("objection_info", "review_status"): "audit_status",
    ("department_info", "department_name"): "department",
    ("school_class", "class_name"): "class_name",
}

# 以 Java 实体为运行期主 schema 的表（SQL 仅补充实体未映射列）
ENTITY_PRIMARY = {
    "objection_info", "objection_process", "student", "department_info", "school_class",
    "users", "sms_verification_code", "screening_result", "audit_log", "vote_info",
    "evaluation_result", "bonus_distribution", "certificate_material", "policy_document",
    "chat_memory", "review_vote", "application_info", "business_info",
}

JAVA_TYPE_MAP = {
    "Long": ("bigint", "20"),
    "Integer": ("int", "11"),
    "int": ("int", "11"),
    "Double": ("double", "-"),
    "double": ("double", "-"),
    "String": ("varchar", "200"),
    "Date": ("datetime", "-"),
    "Boolean": ("tinyint", "1"),
}


def camel_to_snake(name: str) -> str:
    s1 = re.sub(r"(.)([A-Z][a-z]+)", r"\1_\2", name)
    return re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", s1).lower()


def parse_column_line(line: str):
    line = line.strip().rstrip(",")
    if not line.startswith("`"):
        return None
    cm = re.search(r"COMMENT\s+'([^']*)'", line, re.I)
    comment = (cm.group(1) if cm else "").strip()
    m = re.match(r"`(\w+)`\s+(\w+)(?:\(([^)]+)\))?", line, re.I)
    if not m:
        return None
    name, typ, length_part = m.group(1), m.group(2).lower(), m.group(3)
    length = "-"
    if length_part:
        length = length_part.split(",")[0] if typ in ("varchar", "char", "bigint", "int", "tinyint", "decimal") else length_part
    default_display = ""
    if "AUTO_INCREMENT" in line.upper():
        default_display = "自增"
    else:
        dm = re.search(r"DEFAULT\s+(CURRENT_TIMESTAMP|NULL|'[^']*'|\d+(?:\.\d+)?)", line, re.I)
        if dm:
            default_display = dm.group(1).replace("'", "")
        elif "NOT NULL" not in line.upper():
            default_display = "NULL"
    return name, typ, length, comment or name, default_display


def parse_create_tables(content: str) -> dict:
    tables = {}
    for m in re.finditer(
        r"CREATE\s+TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?`(\w+)`\s*\((.*?)\)\s*ENGINE",
        content,
        re.DOTALL | re.I,
    ):
        tname, body = m.group(1), m.group(2)
        if ")" not in body and "PRIMARY KEY" not in body.upper():
            continue
        pk_cols = set()
        pk_m = re.search(r"PRIMARY\s+KEY\s*\(([^)]+)\)", body, re.I)
        if pk_m:
            pk_cols = {c.strip().strip("`") for c in pk_m.group(1).split(",")}
        rows = {}
        for line in body.split("\n"):
            line = line.strip()
            if not line.startswith("`"):
                continue
            parsed = parse_column_line(line)
            if not parsed:
                continue
            name, typ, length, comment, default_display = parsed
            is_pk = "是" if name in pk_cols else "否"
            if "AUTO_INCREMENT" in line.upper() and is_pk == "是":
                default_display = "自增"
            rows[name] = (name, typ, length, comment, is_pk, default_display)
        if rows:
            tables[tname] = rows
    return tables


def parse_alter_columns(content: str, tables: dict):
    for m in re.finditer(
        r"ALTER\s+TABLE\s+`(\w+)`\s+ADD\s+COLUMN\s+(?:IF\s+NOT\s+EXISTS\s+)?`(\w+)`\s+(\w+)(?:\(([^)]+)\))?"
        r"([^;]*?)(?:COMMENT\s+'([^']*)')?",
        content,
        re.I | re.DOTALL,
    ):
        tname, col, typ, length_part, _mid, comment = m.groups()
        typ = typ.lower()
        length = length_part.split(",")[0] if length_part else "-"
        if tname not in tables:
            tables[tname] = {}
        block = _mid or ""
        default_display = "NULL"
        if "AUTO_INCREMENT" in block.upper():
            default_display = "自增"
        else:
            dm = re.search(r"DEFAULT\s+(CURRENT_TIMESTAMP|NULL|'[^']*'|\d+(?:\.\d+)?)", block, re.I)
            if dm:
                default_display = dm.group(1).replace("'", "")
        tables[tname][col] = (col, typ, length, (comment or col).strip(), "否", default_display)

    # 动态 SQL 中的 vote_status
    if "vote_status" in content and "review_vote" in tables:
        if "vote_status" not in tables.get("review_vote", {}):
            tables.setdefault("review_vote", {})["vote_status"] = (
                "vote_status", "varchar", "20", "投票状态", "否", "进行中"
            )


def clean_javadoc(raw: str) -> str:
    if not raw:
        return ""
    lines = []
    for ln in raw.splitlines():
        ln = ln.strip()
        if ln.startswith("*"):
            ln = ln.lstrip("*").strip()
        if not ln or ln.startswith("@") or "serialVersionUID" in ln:
            continue
        if "数据库通用操作" in ln or "implements Serializable" in ln:
            continue
        lines.append(ln)
    return lines[0] if lines else ""


def parse_entities() -> dict:
    """从 *Entity.java 解析（排除 View/VO/Excel）"""
    tables = {}
    for path in sorted(ENTITY_DIR.glob("*Entity.java")):
        if any(x in path.name for x in ("View", "VO", "Excel")):
            continue
        text = path.read_text(encoding="utf-8", errors="ignore")
        text = re.sub(r"/\*\*.*?\*/\s*@TableName", "@TableName", text, count=1, flags=re.DOTALL)
        tm = re.search(r'@TableName\s*\(\s*"(\w+)"\s*\)', text)
        if not tm:
            continue
        tname = tm.group(1)
        pk_field = None
        if re.search(r"@TableId[^;]*\([^)]*type\s*=\s*IdType\.AUTO", text):
            pass
        rows = {}
        field_blocks = re.findall(
            r"/\*\*\s*(.*?)\s*\*/\s*(?:@[^\n;]+(?:\([^)]*\))?\s*)*private\s+(\w+(?:<[^>]+>)?)\s+(\w+)\s*;",
            text,
            re.DOTALL,
        )
        for comment, jtype, fname in field_blocks:
            if fname == "serialVersionUID":
                continue
            col = camel_to_snake(fname)
            base_type = jtype.replace("<T>", "").strip()
            typ, length = JAVA_TYPE_MAP.get(base_type, ("varchar", "200"))
            desc = clean_javadoc(comment) or col
            is_pk = "否"
            default_val = "NULL"
            if re.search(rf"@TableId[^;]*\n[^;]*private\s+{re.escape(jtype)}\s+{fname}", text):
                is_pk = "是"
                if "Long" in jtype or "Integer" in jtype:
                    default_val = "自增"
            elif fname == "counselorAccount" and tname == "counselor":
                is_pk = "是"
            rows[col] = (col, typ, length, desc, is_pk, default_val)
        if rows:
            tables[tname] = rows
    return tables


def _resolve_alias(tname: str, col: str) -> str:
    return COLUMN_ALIASES.get((tname, col), col)


def _enrich_comment(row, entity_row):
    """实体中文说明优先于 SQL COMMENT"""
    col, typ, length, comment, pk, default = row
    if entity_row and entity_row[3] and entity_row[3] != col:
        comment = entity_row[3]
    elif comment == col and entity_row and entity_row[3]:
        comment = entity_row[3]
    return (col, typ, length, comment, pk, default)


def merge_tables(sql_tables: dict, entity_tables: dict) -> dict:
    merged = {}
    all_names = set(TABLE_ORDER) | set(sql_tables) | set(entity_tables)
    for tname in TABLE_ORDER:
        if tname not in all_names:
            continue
        ent = entity_tables.get(tname, {})
        sql = sql_tables.get(tname, {})
        row_map = {}
        if tname in ENTITY_PRIMARY and ent:
            row_map.update(ent)
            ent_cols = set(ent.keys())
            for col, row in sql.items():
                canon = _resolve_alias(tname, col)
                if canon in ent_cols or col in ent_cols:
                    if canon in row_map:
                        row_map[canon] = _enrich_comment(row_map[canon], ent.get(canon))
                    continue
                extra = list(row)
                extra[3] = f"{row[3]}（SQL扩展）" if row[3] != col else f"{col}（SQL扩展）"
                row_map[col] = tuple(extra)
        else:
            row_map.update(sql)
            for col, row in ent.items():
                if col not in row_map:
                    row_map[col] = row
                else:
                    row_map[col] = _enrich_comment(row_map[col], row)
        if row_map:
            merged[tname] = row_map
    for tname in sorted(all_names - set(merged)):
        merged[tname] = dict(entity_tables.get(tname) or sql_tables.get(tname, {}))
    return merged


def post_process(merged: dict) -> dict:
    """迁移脚本中有、实体/SQL 片段可能未解析到的列"""
    extras = {
        "bonus_distribution": {
            "bank_card_no": ("bank_card_no", "varchar", "50", "银行卡号", "否", "NULL"),
            "bank_name": ("bank_name", "varchar", "100", "开户银行", "否", "NULL"),
            "card_holder_name": ("card_holder_name", "varchar", "50", "持卡人姓名", "否", "NULL"),
        },
        "systemnotice": {
            "is_read": ("is_read", "tinyint", "1", "是否已读（0未读/1已读）", "否", "0"),
        },
        "review_vote": {
            "vote_status": ("vote_status", "varchar", "20", "投票状态", "否", "进行中"),
            "termination_deadline": (
                "termination_deadline", "datetime", "-", "投票截止/终止时间", "否", "NULL"
            ),
        },
        "application_info": {
            "academic_year": ("academic_year", "varchar", "20", "学年", "否", "NULL"),
        },
        "sms_verification_code": {
            "expire_time": ("expire_time", "datetime", "-", "验证码过期时间", "否", "NULL"),
            "used": ("used", "tinyint", "1", "是否已使用", "否", "0"),
        },
        "config": {
            "name": ("name", "varchar", "100", "参数名", "否", "NULL"),
        },
    }
    for tname, cols in extras.items():
        if tname not in merged:
            continue
        for col, row in cols.items():
            if col not in merged[tname]:
                merged[tname][col] = row
    return merged


def rows_to_list(row_map: dict) -> list:
    pk_first = sorted(row_map.values(), key=lambda r: (0 if r[4] == "是" else 1, r[0]))
    return [[i] + list(r) for i, r in enumerate(pk_first, 1)]


def load_all_tables() -> dict:
    sql_tables = {}
    for path in sorted(DB_DIR.glob("*.sql")):
        if path.name in SKIP_SQL or path.name.startswith("xxl_job"):
            continue
        content = path.read_text(encoding="utf-8", errors="ignore")
        for t, rows in parse_create_tables(content).items():
            if t not in sql_tables:
                sql_tables[t] = {}
            sql_tables[t].update(rows)
        parse_alter_columns(content, sql_tables)

    entity_tables = parse_entities()
    merged = merge_tables(sql_tables, entity_tables)
    return post_process(merged)


def style_sheet(ws, title: str, field_rows: list):
    header_fill = PatternFill("solid", fgColor="4472C4")
    header_font = Font(color="FFFFFF", bold=True)
    thin = Side(style="thin")
    border = Border(left=thin, right=thin, top=thin, bottom=thin)

    ws.merge_cells(start_row=1, start_column=1, end_row=1, end_column=len(HEADERS))
    c = ws.cell(1, 1, value=title)
    c.font = Font(bold=True, size=12)
    c.alignment = Alignment(horizontal="center", vertical="center")
    ws.append(HEADERS)
    for cell in ws[2]:
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center", wrap_text=True)
    for row in field_rows:
        ws.append(row)
    for r in ws.iter_rows(min_row=2, max_row=ws.max_row, min_col=1, max_col=len(HEADERS)):
        for cell in r:
            cell.border = border
            cell.alignment = Alignment(vertical="center", wrap_text=True)
    widths = [6, 24, 12, 8, 32, 6, 20]
    for i, w in enumerate(widths, 1):
        ws.column_dimensions[get_column_letter(i)].width = w
    ws.freeze_panes = "A3"


def write_excel(merged: dict):
    OUT_XLSX.parent.mkdir(parents=True, exist_ok=True)
    wb = Workbook()

    idx_ws = wb.active
    idx_ws.title = "表目录"
    idx_headers = ["序号", "表名", "中文说明", "字段数", "数据库"]
    idx_ws.append(idx_headers)
    header_fill = PatternFill("solid", fgColor="2F5496")
    header_font = Font(color="FFFFFF", bold=True)

    ordered = [t for t in TABLE_ORDER if t in merged]
    ordered += sorted(set(merged.keys()) - set(ordered))

    for i, tname in enumerate(ordered, 1):
        idx_ws.append([i, tname, TABLE_COMMENTS.get(tname, tname), len(merged[tname]), "springboot3w7p13w26"])
    for cell in idx_ws[1]:
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center")

    all_rows = []
    global_idx = 0
    for tname in ordered:
        title = f"表名：{tname}（{TABLE_COMMENTS.get(tname, tname)}）"
        field_list = rows_to_list(merged[tname])
        sheet_name = tname[:31]
        ws = wb.create_sheet(sheet_name)
        style_sheet(ws, title, field_list)
        for row in field_list:
            global_idx += 1
            all_rows.append([global_idx, tname, TABLE_COMMENTS.get(tname, tname)] + row[1:])

    master = wb.create_sheet("全部字段总表", 0)
    master.merge_cells(start_row=1, start_column=1, end_row=1, end_column=9)
    tc = master.cell(1, 1, value="奖助学金管理系统 — 全部表字段汇总（springboot3w7p13w26）")
    tc.font = Font(bold=True, size=12)
    tc.alignment = Alignment(horizontal="center", vertical="center")
    master_headers = ["全局序号", "表名", "表中文说明"] + HEADERS[1:]
    master.append(master_headers)
    thin = Side(style="thin")
    border = Border(left=thin, right=thin, top=thin, bottom=thin)
    for cell in master[2]:
        cell.fill = header_fill
        cell.font = header_font
        cell.alignment = Alignment(horizontal="center", wrap_text=True)
    for row in all_rows:
        master.append(row)
    for r in master.iter_rows(min_row=2, max_row=master.max_row, min_col=1, max_col=9):
        for cell in r:
            cell.border = border
            cell.alignment = Alignment(vertical="center", wrap_text=True)
    for i, w in enumerate([8, 22, 16, 6, 22, 12, 8, 32, 6, 8, 18], 1):
        master.column_dimensions[get_column_letter(i)].width = w
    master.freeze_panes = "A3"

    out = OUT_XLSX
    try:
        wb.save(out)
    except PermissionError:
        out = OUT_XLSX.with_name(OUT_XLSX.stem + "_generated.xlsx")
        wb.save(out)
        print(f"WARN: 原文件被占用，已写入: {out}")
    total_fields = sum(len(merged[t]) for t in ordered)
    print(f"Excel: {out}")
    print(f"  表数量: {len(ordered)}, 字段总数: {total_fields}, Sheet数: {len(ordered) + 2}")


def write_markdown(merged: dict):
    lines = [
        "# 数据库表设计",
        "",
        f"> 数据库名：`springboot3w7p13w26`。共 **{len(merged)}** 张表，完整字段见 "
        f"**[数据库表设计.xlsx](./数据库表设计.xlsx)**（含「表目录」「全部字段总表」及每表独立 Sheet）。",
        "",
    ]
    ordered = [t for t in TABLE_ORDER if t in merged]
    ordered += sorted(set(merged.keys()) - set(ordered))
    for idx, tname in enumerate(ordered, 1):
        title = TABLE_COMMENTS.get(tname, tname)
        lines.append(f"## 表{idx} {title}（`{tname}`）— {len(merged[tname])} 个字段")
        lines.append("")
        lines.append("| 序号 | 字段名称 | 类型 | 长度 | 字段说明 | 主键 | 默认值 |")
        lines.append("|:----:|----------|------|------|----------|:----:|--------|")
        for i, row in enumerate(rows_to_list(merged[tname]), 1):
            lines.append("| " + " | ".join([str(i)] + [str(x) for x in row[1:]]) + " |")
        lines.append("")
    OUT_MD.write_text("\n".join(lines), encoding="utf-8")
    print(f"Markdown: {OUT_MD}")


def main():
    merged = load_all_tables()
    write_excel(merged)
    write_markdown(merged)


if __name__ == "__main__":
    main()

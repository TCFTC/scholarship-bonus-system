# -*- coding: utf-8 -*-
"""将第四章论文稿中的英文数据表名改为中文表名（不修改代码块内容）。"""
from pathlib import Path
import re

path = Path(__file__).resolve().parents[1] / "docs/论文/第四章-功能模块实现.md"
text = path.read_text(encoding="utf-8")

TABLE_CN = {
    "application_info": "申请信息表",
    "review_vote": "评议投票表",
    "vote_info": "投票信息表",
    "exam_score": "考试成绩表",
    "comprehensive_ranking": "综合排名表",
    "class_announcement": "班级公告表",
    "objection_info": "异议信息表",
    "objection_process": "异议处理表",
    "objection_chat": "异议申诉聊天表",
    "systemnotice": "系统通知表",
    "bonus_distribution": "奖金发放表",
    "business_info": "奖助学金项目表",
    "policy_document": "政策文档表",
    "chat_memory": "AI对话记忆表",
    "disciplinary_record": "违纪记录表",
    "audit_log": "审核日志表",
    "evaluation_result": "评定结果表",
    "certificate_material": "AI证明材料审核表",
    "screening_result": "智能筛查结果表",
    "department_info": "院系信息表",
    "school_class": "班级表",
    "academic_affairs": "教务工作人员表",
    "review_discussion": "评议评论表",
    "student": "学生表",
    "counselor": "辅导员表",
    "users": "管理员表",
    "config": "系统配置表",
    "syslog": "系统日志表",
}

order = sorted(TABLE_CN.keys(), key=len, reverse=True)


def replace_prose(segment: str) -> str:
    for en in order:
        cn = TABLE_CN[en]
        segment = segment.replace(f"`{en}`", cn)
        segment = re.sub(rf"\b{en}\b", cn, segment)
    return segment


parts = re.split(r"(```[\s\S]*?```)", text)
out = []
for part in parts:
    if part.startswith("```"):
        out.append(part)
    else:
        out.append(replace_prose(part))
new_text = "".join(out)

# 误替换修正
fixes = [
    ("教务工作人员表端", "教务端"),
    ("教务工作人员表角色", "教务角色"),
    ("tableName=教务工作人员表", "tableName 为教务角色标识"),
    ("tableName=辅导员表", "tableName 为辅导员角色标识"),
    ("tableName=学生表", "tableName 为学生角色标识"),
    ("tableName=管理员表", "tableName 为管理员角色标识"),
    ("`tableName` 分别为 考试成绩表Score", "前端菜单 tableName 分别为 examScore"),
    ("（考试成绩表Score、综合排名表Ranking）", "（examScore、comprehensiveRanking）"),
    ("Session 中 `tableName=学生表`", "Session 中 tableName 为学生角色标识"),
    ("`tableName=辅导员表`", "tableName 为辅导员角色标识"),
    ("管理员 `tableName=管理员表`", "管理员 tableName 为 users"),
    ("用户角色为管理员，", "userRole 为 users，"),
    ("角色为教务工作人员表", "角色为教务"),
    ("辅导员表、教务工作人员表、管理员表等", "辅导员、教务、管理员等"),
    ("维护 院系信息表、`班级表`、学生表、辅导员表、教务工作人员表", "维护院系信息表、班级表、学生表、辅导员表、教务工作人员表"),
]
for old, new in fixes:
    new_text = new_text.replace(old, new)

insert = "> 数据表在正文中使用中文表名；代码引用块内保留英文类名、字段名与角色标识，便于与源码对照。\n"
if "数据表在正文中使用中文表名" not in new_text:
    marker = "> **AI 证明材料"
    if marker in new_text:
        new_text = new_text.replace(marker, insert + marker)

path.write_text(new_text, encoding="utf-8")
print("written:", path)
for en in TABLE_CN:
    if re.search(rf"(?<!表)\b{en}\b", new_text.split("```")[0] if "```" in new_text else new_text):
        # rough: count outside first code block only
        pass
remaining = [en for en in TABLE_CN if en in re.sub(r"```[\s\S]*?```", "", new_text)]
print("remaining EN tables in prose:", remaining)

# -*- coding: utf-8 -*-
"""按论文 3.3.2 规范生成 docs/论文/数据库表描述.md"""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "scripts"))
from generate_db_schema_excel import (  # noqa: E402
    TABLE_COMMENTS,
    TABLE_ORDER,
    load_all_tables,
    rows_to_list,
)

OUT = ROOT / "docs" / "论文" / "数据库表描述.md"

# 表用途首句（论文体）；字段列表由脚本从 schema 补充
TABLE_INTRO = {
    "department_info": "维护院校院系基础数据",
    "school_class": "主要维护班级基础数据，支撑学生归属与辅导员管辖范围划分",
    "student": "用于存储学生基础信息与登录账号",
    "counselor": "主要用来保存辅导员账号及所辖班级等档案信息",
    "academic_affairs": "存储教务工作人员账号、身份信息、联系电话、办公地点及头像等基础资料",
    "users": "用于存储系统管理员账号及权限信息",
    "token": "记录用户登录后颁发的访问令牌及会话关联信息",
    "business_info": "维护可申报的奖助学金项目名称、类别、金额标准及展示信息等",
    "application_info": "主要用于保存学生提交的奖助学金业务申请记录",
    "audit_log": "记录申请等业务数据的多级审核轨迹，便于过程追溯",
    "bonus_distribution": "在申请终审通过后维护奖金发放计划及学生银行卡信息",
    "certificate_material": "保存证明材料图片路径及 OCR、AI 核验结果，支撑智能材料审核",
    "review_vote": "由辅导员创建班级评议投票事项，组织民主评议并支持提交教务复核",
    "vote_info": "记录学生对评议投票的具体投票行为，实现跨表关联与防重复投票",
    "evaluation_result": "记录班级评定结果及教务审核状态，与评议投票业务相衔接",
    "review_discussion": "保存评议投票下的评论、回复及点赞/踩等互动数据",
    "exam_score": "记录学生各科目考试成绩及录入人、院系班级等关联信息",
    "comprehensive_ranking": "统计学生学分、成绩并生成班级综合排名，为评定与筛查提供依据",
    "class_announcement": "主要存储班级公告标题、内容、发布时间、配图及发布辅导员等信息",
    "disciplinary_record": "记录学生违纪类型、说明、发生时间及处理状态，供评定参考",
    "screening_result": "保存智能筛查任务执行结果及推荐学生名单等汇总数据",
    "objection_info": "用于记录学生针对公示或评定结果提出的异议申诉内容",
    "objection_process": "记录异议受理后的处理过程、处理结果及与申请/发放业务的关联信息",
    "objection_chat": "存储异议申诉过程中师生之间的即时聊天消息",
    "systemnotice": "向指定角色或用户推送系统通知、业务提醒及公告类消息",
    "storeup": "存储用户收藏的业务数据引用及展示信息",
    "policy_document": "存储奖助政策原文及 RAG 向量检索所需的分块与分类信息",
    "chat_memory": "持久化 AI 智能助手多轮对话的会话与消息记录",
    "config": "维护系统轮播图、背景图等界面配置参数",
    "syslog": "记录用户操作日志、请求参数、IP 及耗时等审计信息",
    "sms_verification_code": "保存短信验证码、手机号、角色及有效期等注册/找回密码数据",
    "email_config": "配置系统发件邮箱、SMTP 服务器及 SSL 等邮件发送参数",
}

SKIP_IN_PROSE = {"id", "add_time", "created_at", "updated_at"}

# 实体无注释或 schema 未合并时的字段列举（论文用语）
MANUAL_FIELD_LIST = {
    "audit_log": "来源表名、记录ID、审核前状态、审核后状态、审核角色、审核账号、审核意见、审核时间、申请名称",
    "bonus_distribution": "申请ID、学号、学生姓名、奖助名称、金额、银行卡号、开户银行、持卡人姓名、计划发放日期、发放状态",
    "disciplinary_record": "学号、学生姓名、院系、班级、违纪类型、违纪说明、违纪时间、处理状态",
    "screening_result": "学号、学生姓名、院系、班级、成绩筛查、学籍筛查、违纪筛查、综合结论、筛查时间",
    "objection_chat": "异议ID、发送人姓名、发送人角色、消息内容、发送时间",
}

COL_LABEL = {
    "cross_ref_id": "跨表主键id",
    "cross_user_id": "跨表用户id",
    "student_no": "学号",
    "student_name": "学生姓名",
    "business_name": "申请名称",
    "total_amount": "金额",
    "uploaded_file": "上传文件",
    "is_read": "是否已读",
    "target_role": "目标角色",
    "target_user_id": "目标用户ID",
}


# 字段说明 -> 论文用中文名（去掉括号、枚举说明）
def field_label(desc: str, col: str = "") -> str:
    if col in COL_LABEL:
        return COL_LABEL[col]
    if not desc:
        return ""
    d = desc.split("：")[0].split(":")[0].split("（")[0].split("(")[0].strip()
    for s in ("（SQL扩展）", "SQL扩展", "主键id", "主键"):
        d = d.replace(s, "")
    return d.strip() or desc


def build_field_list(tname: str, rows: list) -> str:
    if tname in MANUAL_FIELD_LIST:
        return MANUAL_FIELD_LIST[tname]
    labels = []
    for row in rows:
        col, _, _, desc, _, _ = row[1:]
        if col in SKIP_IN_PROSE:
            continue
        lab = field_label(desc, col)
        if lab and lab not in labels:
            labels.append(lab)
    if not labels:
        return "主键及业务相关字段"
    if len(labels) > 14:
        return "、".join(labels[:14]) + "等"
    return "、".join(labels)


def main():
    merged = load_all_tables()
    lines = [
        "# 数据库表描述（论文 3.3.2 用）",
        "",
        "> 数据库名：`springboot3w7p13w26`，共 **32** 张表。",
        "> 写法与论文「3.3.2 数据库表结构设计」一致：先文字说明表用途与主要字段，再写「如表 3.N 所示」；",
        "> **字段明细表**（字段名称、类型、长度、字段说明、主键、默认值）见 [数据库表设计.md](./数据库表设计.md)、[数据库表设计.xlsx](./数据库表设计.xlsx)。",
        "> 表序号 3.1～3.32 与 [数据库表设计.md](./数据库表设计.md) 中「表1～表32」一一对应，粘贴 Word 时可按学校格式微调表号。",
        "",
        "在本系统中，数据库表结构设计是数据库设计的核心内容之一。系统共创建 32 张数据表，用于存储用户与组织机构、奖助申请与审核、评议投票、学业数据、异议申诉、智能服务及系统运维等不同类型数据，各表说明如下。",
        "",
    ]

    ordered = [t for t in TABLE_ORDER if t in merged]
    for idx, tname in enumerate(ordered, 1):
        cn = TABLE_COMMENTS.get(tname, tname)
        display = "管理员信息表" if tname == "users" else f"{cn}表"
        intro = TABLE_INTRO.get(tname, f"用于存储{cn}相关业务数据")
        fields = build_field_list(tname, rows_to_list(merged[tname]))
        sec = f"3.{idx}"
        lines.append(f"**{display}（`{tname}`）**：{intro}，该表包括{fields}，如表 {sec} 所示。")
        lines.append("")
        lines.append(f"**表 {sec}　{display}（`{tname}`）**")
        lines.append("")
        lines.append(f"（字段结构见 [数据库表设计.md](./数据库表设计.md) 表{idx} {cn}）")
        lines.append("")

    OUT.write_text("\n".join(lines), encoding="utf-8")
    print(f"Wrote {OUT} ({len(ordered)} tables)")


if __name__ == "__main__":
    main()

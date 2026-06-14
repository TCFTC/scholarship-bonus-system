# -*- coding: utf-8 -*-
"""生成奖助学金系统 ER 图：1 张总览 + 3 张分模块（Chen 记法）"""
import math
import os
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch, RegularPolygon
import matplotlib

matplotlib.rcParams["font.sans-serif"] = ["Microsoft YaHei", "SimHei", "Arial Unicode MS"]
matplotlib.rcParams["axes.unicode_minus"] = False

OUT_DIR = r"d:\奖助学金管理系统的设计与实现\springboot\docs\论文"
ROOT_DIR = r"d:\奖助学金管理系统的设计与实现\springboot"
EW, EH = 1.65, 0.52

# 每张图: title, entities{name:(x,y,color)}, relations[(菱形, A, B, ca, cb)]
DIAGRAMS = {
    "奖助学金系统ER图-简略总览.png": {
        "title": "奖助学金管理系统 ER 图",
        "subtitle": "",
        "figsize": (16, 11),
        "xlim": (0, 16),
        "ylim": (0, 11),
        "simple": True,
        "entities": {
            "管理员": (2.0, 9.5, "#AED6F1"),
            "辅导员": (6.0, 9.5, "#AED6F1"),
            "学生": (10.0, 9.5, "#AED6F1"),
            "教务": (14.0, 9.5, "#AED6F1"),
            "奖助学金项目": (3.0, 6.0, "#D5F5E3"),
            "申请信息": (8.5, 6.0, "#D5F5E3"),
            "奖金发放": (14.0, 6.0, "#D5F5E3"),
            "评议投票": (3.0, 2.5, "#FDEBD0"),
            "评定结果": (8.5, 2.5, "#FDEBD0"),
            "异议信息": (14.0, 2.5, "#FADBD8"),
        },
        "relations": [
            ("维护", "管理员", "奖助学金项目", "1", "N", 2.5, 8.0),
            ("对应", "奖助学金项目", "申请信息", "1", "N", 5.5, 6.5),
            ("提交", "学生", "申请信息", "1", "N", 9.2, 8.3),
            ("审核", "辅导员", "申请信息", "1", "N", 7.0, 8.5),
            ("终审", "教务", "申请信息", "1", "N", 10.8, 8.5),
            ("生成", "申请信息", "奖金发放", "1", "1", 11.2, 6.5),
            ("发起", "辅导员", "评议投票", "1", "N", 4.5, 5.0),
            ("被评议", "学生", "评议投票", "1", "N", 7.0, 5.0),
            ("评定", "评议投票", "评定结果", "1", "1", 5.75, 4.5),
            ("审核", "教务", "评定结果", "1", "N", 11.5, 4.8),
            ("提交", "学生", "异议信息", "1", "N", 12.5, 6.8),
            ("关联", "评议投票", "异议信息", "1", "N", 8.5, 0.9),
        ],
    },
    "奖助学金系统ER图-01总览.png": {
        "title": "奖助学金管理系统 ER 图 · 总览",
        "subtitle": "展示组织、申请、评议、学业四条主链路的核心实体",
        "figsize": (14, 9),
        "xlim": (0, 14),
        "ylim": (0, 9),
        "entities": {
            "院系": (2, 7.5, "#D6EAF8"),
            "班级": (5, 7.5, "#D6EAF8"),
            "学生": (8, 7.5, "#AED6F1"),
            "辅导员": (11, 7.5, "#AED6F1"),
            "教务": (2, 5.0, "#AED6F1"),
            "管理员": (5, 5.0, "#AED6F1"),
            "奖助学金项目": (8, 5.0, "#D5F5E3"),
            "申请信息": (11, 5.0, "#D5F5E3"),
            "评议投票": (3.5, 2.5, "#FDEBD0"),
            "评定结果": (7, 2.5, "#FDEBD0"),
            "奖金发放": (10.5, 2.5, "#D5F5E3"),
            "智能筛查": (12.5, 7.5, "#E8DAEF"),
        },
        "relations": [
            ("包含", "院系", "班级", "1", "N"),
            ("包含", "班级", "学生", "1", "N"),
            ("管理", "辅导员", "班级", "1", "N"),
            ("维护", "管理员", "奖助学金项目", "1", "N"),
            ("对应", "奖助学金项目", "申请信息", "1", "N"),
            ("提交", "学生", "申请信息", "1", "N"),
            ("审核", "辅导员", "申请信息", "1", "N"),
            ("终审", "教务", "申请信息", "1", "N"),
            ("生成", "申请信息", "奖金发放", "1", "1"),
            ("发起", "辅导员", "评议投票", "1", "N"),
            ("被评议", "学生", "评议投票", "1", "N"),
            ("评定", "评议投票", "评定结果", "1", "1"),
            ("审核", "教务", "评定结果", "1", "N"),
            ("筛查", "学生", "智能筛查", "1", "1"),
        ],
    },
    "奖助学金系统ER图-02组织与学业.png": {
        "title": "奖助学金管理系统 ER 图 · 组织与学业监管",
        "subtitle": "院系—班级—学生组织体系，及成绩、排名、违纪、智能筛查",
        "figsize": (14, 10),
        "xlim": (0, 14),
        "ylim": (0, 10),
        "entities": {
            "院系": (2, 8.5, "#D6EAF8"),
            "班级": (5, 8.5, "#D6EAF8"),
            "辅导员": (8, 8.5, "#AED6F1"),
            "教务": (11, 8.5, "#AED6F1"),
            "管理员": (13, 8.5, "#AED6F1"),
            "学生": (5, 6.5, "#AED6F1"),
            "班级公告": (11, 6.5, "#E5E8E8"),
            "考试成绩": (2, 4.0, "#E8DAEF"),
            "综合排名": (5, 4.0, "#E8DAEF"),
            "违纪记录": (8, 4.0, "#E8DAEF"),
            "智能筛查": (11, 4.0, "#E8DAEF"),
            "系统通知": (5, 1.5, "#E5E8E8"),
            "系统日志": (11, 1.5, "#E5E8E8"),
        },
        "relations": [
            ("包含", "院系", "班级", "1", "N"),
            ("包含", "班级", "学生", "1", "N"),
            ("管理", "辅导员", "班级", "1", "N"),
            ("发布", "辅导员", "班级公告", "1", "N"),
            ("归属", "班级", "班级公告", "1", "N"),
            ("录入", "教务", "考试成绩", "1", "N"),
            ("拥有", "学生", "考试成绩", "1", "N"),
            ("计算", "考试成绩", "综合排名", "1", "N"),
            ("排名", "学生", "综合排名", "1", "N"),
            ("登记", "学生", "违纪记录", "1", "N"),
            ("筛查", "学生", "智能筛查", "1", "1"),
            ("影响", "违纪记录", "智能筛查", "N", "1"),
            ("影响", "考试成绩", "智能筛查", "N", "1"),
            ("推送", "学生", "系统通知", "1", "N"),
            ("推送", "辅导员", "系统通知", "1", "N"),
            ("推送", "教务", "系统通知", "1", "N"),
            ("记录", "管理员", "系统日志", "1", "N"),
        ],
    },
    "奖助学金系统ER图-03申请与发放.png": {
        "title": "奖助学金管理系统 ER 图 · 申请与奖金发放",
        "subtitle": "项目发布、学生申请、两级审核、材料上传与奖金发放",
        "figsize": (14, 9),
        "xlim": (0, 14),
        "ylim": (0, 9),
        "entities": {
            "管理员": (2, 7.0, "#AED6F1"),
            "奖助学金项目": (5, 7.0, "#D5F5E3"),
            "学生": (8, 7.0, "#AED6F1"),
            "辅导员": (11, 7.0, "#AED6F1"),
            "教务": (13, 7.0, "#AED6F1"),
            "申请信息": (5, 4.5, "#D5F5E3"),
            "AI证明材料": (9, 4.5, "#F9E79F"),
            "审核日志": (2, 4.5, "#E5E8E8"),
            "收藏": (13, 4.5, "#E5E8E8"),
            "奖金发放": (7, 2.0, "#D5F5E3"),
            "系统通知": (11, 2.0, "#E5E8E8"),
        },
        "relations": [
            ("维护", "管理员", "奖助学金项目", "1", "N"),
            ("归档", "管理员", "审核日志", "1", "N"),
            ("对应", "奖助学金项目", "申请信息", "1", "N"),
            ("被收藏", "奖助学金项目", "收藏", "1", "N"),
            ("提交", "学生", "申请信息", "1", "N"),
            ("收藏", "学生", "收藏", "1", "N"),
            ("审核", "辅导员", "申请信息", "1", "N"),
            ("终审", "教务", "申请信息", "1", "N"),
            ("上传", "申请信息", "AI证明材料", "1", "N"),
            ("记录", "申请信息", "审核日志", "1", "N"),
            ("生成", "申请信息", "奖金发放", "1", "1"),
            ("归属", "学生", "奖金发放", "1", "N"),
            ("推送", "申请信息", "系统通知", "1", "N"),
        ],
    },
    "奖助学金系统ER图-04评议与异议.png": {
        "title": "奖助学金管理系统 ER 图 · 评议评定与异议申诉",
        "subtitle": "班级评议投票、评定结果审核、异议处理与在线沟通",
        "figsize": (14, 10),
        "xlim": (0, 14),
        "ylim": (0, 10),
        "entities": {
            "辅导员": (2, 8.5, "#AED6F1"),
            "学生": (5, 8.5, "#AED6F1"),
            "教务": (8, 8.5, "#AED6F1"),
            "评议投票": (3.5, 6.0, "#FDEBD0"),
            "投票信息": (7, 6.0, "#FDEBD0"),
            "评定结果": (10.5, 6.0, "#FDEBD0"),
            "评议评论": (13, 6.0, "#FDEBD0"),
            "异议信息": (3.5, 3.0, "#FADBD8"),
            "异议处理": (7, 3.0, "#FADBD8"),
            "异议聊天": (10.5, 3.0, "#FADBD8"),
            "系统通知": (7, 0.8, "#E5E8E8"),
        },
        "relations": [
            ("发起", "辅导员", "评议投票", "1", "N"),
            ("被评议", "学生", "评议投票", "1", "N"),
            ("产生", "评议投票", "投票信息", "1", "N"),
            ("投票", "学生", "投票信息", "1", "N"),
            ("评定", "辅导员", "评定结果", "1", "N"),
            ("关联", "评议投票", "评定结果", "1", "1"),
            ("审核", "教务", "评定结果", "1", "N"),
            ("评论", "评议投票", "评议评论", "1", "N"),
            ("提交", "学生", "异议信息", "1", "N"),
            ("关联", "评议投票", "异议信息", "1", "N"),
            ("处理", "辅导员", "异议处理", "1", "N"),
            ("关联", "异议信息", "异议处理", "1", "N"),
            ("沟通", "异议信息", "异议聊天", "1", "N"),
            ("推送", "评定结果", "系统通知", "1", "N"),
            ("推送", "异议处理", "系统通知", "1", "N"),
        ],
    },
}


def draw_entity(ax, name, x, y, color):
    ax.add_patch(FancyBboxPatch(
        (x - EW / 2, y - EH / 2), EW, EH,
        boxstyle="round,pad=0.06,rounding_size=0.06",
        linewidth=1.2, edgecolor="#2C3E50", facecolor=color, zorder=4))
    ax.text(x, y, name, ha="center", va="center", fontsize=9.5, fontweight="bold", zorder=5)


def draw_diamond(ax, x, y, label, radius=0.58):
    ax.add_patch(RegularPolygon(
        (x, y), numVertices=4, radius=radius, orientation=math.pi / 4,
        facecolor="#FFF9E6", edgecolor="#B7950B", linewidth=1.1, zorder=3))
    ax.text(x, y, label, ha="center", va="center", fontsize=7.5, color="#333", zorder=6)


def relate(ax, entities, label, ea, eb, ca, cb, mx=None, my=None, dr=0.58):
    x1, y1 = entities[ea][0], entities[ea][1]
    x2, y2 = entities[eb][0], entities[eb][1]
    if mx is None:
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    draw_diamond(ax, mx, my, label, dr)
    ax.plot([x1, mx, x2], [y1, my, y2], color="#555", lw=1.0, zorder=1)
    t = 0.22
    ax.text(x1 + (mx - x1) * t, y1 + (my - y1) * t, ca, fontsize=8, color="#C0392B",
            fontweight="bold", zorder=7, ha="center", va="center",
            bbox=dict(boxstyle="circle,pad=0.12", fc="white", ec="none", alpha=0.95))
    ax.text(x2 + (mx - x2) * t, y2 + (my - y2) * t, cb, fontsize=8, color="#C0392B",
            fontweight="bold", zorder=7, ha="center", va="center",
            bbox=dict(boxstyle="circle,pad=0.12", fc="white", ec="none", alpha=0.95))


def render(cfg, filename):
    fig, ax = plt.subplots(figsize=cfg["figsize"], dpi=170)
    ax.set_xlim(*cfg["xlim"])
    ax.set_ylim(*cfg["ylim"])
    ax.axis("off")
    ax.set_title(cfg["title"], fontsize=15, fontweight="bold", pad=10)
    if cfg.get("subtitle"):
        ax.text(cfg["xlim"][1] / 2, cfg["ylim"][1] - 0.35, cfg["subtitle"],
                ha="center", va="top", fontsize=9, color="#666")

    entities = cfg["entities"]
    if cfg.get("simple"):
        # 三行分区虚线，便于对齐阅读
        for y in (8.2, 4.2):
            ax.axhline(y, color="#E0E0E0", ls="--", lw=0.8, zorder=0)
    for name, (x, y, c) in entities.items():
        draw_entity(ax, name, x, y, c)
    for rel in cfg["relations"]:
        dr = 0.48 if cfg.get("simple") else 0.58
        if len(rel) == 7:
            relate(ax, entities, rel[0], rel[1], rel[2], rel[3], rel[4], rel[5], rel[6], dr=dr)
        else:
            relate(ax, entities, *rel, dr=dr)

    if cfg.get("simple"):
        ax.legend(handles=[
            mpatches.Patch(color="#AED6F1", label="角色"),
            mpatches.Patch(color="#D5F5E3", label="申请/发放"),
            mpatches.Patch(color="#FDEBD0", label="评议"),
            mpatches.Patch(color="#FADBD8", label="异议"),
            mpatches.Patch(color="#FFF9E6", label="关系◇"),
        ], loc="lower center", ncol=5, frameon=False, fontsize=9)
    else:
        ax.legend(handles=[
            mpatches.Patch(color="#D6EAF8", label="组织"),
            mpatches.Patch(color="#AED6F1", label="角色"),
            mpatches.Patch(color="#D5F5E3", label="申请/发放"),
            mpatches.Patch(color="#FDEBD0", label="评议"),
            mpatches.Patch(color="#E8DAEF", label="学业"),
            mpatches.Patch(color="#FADBD8", label="异议"),
            mpatches.Patch(color="#E5E8E8", label="系统"),
            mpatches.Patch(color="#FFF9E6", label="关系◇"),
        ], loc="lower center", ncol=4, frameon=False, fontsize=8)

    path = os.path.join(OUT_DIR, filename)
    plt.tight_layout()
    plt.savefig(path, bbox_inches="tight", facecolor="white")
    plt.close(fig)
    print(f"OK {filename}  实体{len(entities)}  关系{len(cfg['relations'])}")
    return path


if __name__ == "__main__":
    os.makedirs(OUT_DIR, exist_ok=True)
    paths = []
    for fname, cfg in DIAGRAMS.items():
        paths.append(render(cfg, fname))
    # 简略总览同步到英文文件名，避免中文路径打不开
    import shutil
    simple = os.path.join(OUT_DIR, "奖助学金系统ER图-简略总览.png")
    er_dir = os.path.join(os.path.dirname(OUT_DIR), "er-diagrams")
    os.makedirs(er_dir, exist_ok=True)
    shutil.copy(simple, os.path.join(OUT_DIR, "奖助学金系统总ER图.png"))
    shutil.copy(simple, os.path.join(er_dir, "简略总览ER图.png"))
    shutil.copy(simple, os.path.join(er_dir, "总览ER图.png"))
    shutil.copy(simple, os.path.join(ROOT_DIR, "ER-overview.png"))
    desktop = os.path.join(os.path.expanduser("~"), "Desktop", "ER-overview.png")
    try:
        shutil.copy(simple, desktop)
        print("桌面副本:", desktop)
    except OSError as e:
        print("桌面副本跳过:", e)
    print("主文件:", os.path.join(ROOT_DIR, "ER-overview.png"))
    # 导出桌面可打开的独立 HTML
    try:
        import subprocess
        export_script = os.path.join(OUT_DIR, "export_er_viewer.py")
        if os.path.exists(export_script):
            subprocess.run(["python", export_script], check=False)
    except OSError as e:
        print("导出 HTML 跳过:", e)

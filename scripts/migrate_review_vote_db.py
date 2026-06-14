# -*- coding: utf-8 -*-
"""补齐 review_vote 表缺失字段（vote_status、教务审核相关列）"""
import pymysql
from pathlib import Path

DB = dict(host="127.0.0.1", user="root", password="123456", database="springboot3w7p13w26", charset="utf8mb4")

MIGRATIONS = [
    (
        "vote_status",
        "ALTER TABLE `review_vote` ADD COLUMN `vote_status` varchar(20) DEFAULT '进行中' "
        "COMMENT '投票状态' AFTER `termination_deadline`",
    ),
    (
        "submit_to_academic",
        "ALTER TABLE `review_vote` ADD COLUMN `submit_to_academic` varchar(10) DEFAULT '否' "
        "COMMENT '是否提交教务审核(是/否)' AFTER `discuss_count`",
    ),
    (
        "academic_audit_status",
        "ALTER TABLE `review_vote` ADD COLUMN `academic_audit_status` varchar(20) DEFAULT '无需审核' "
        "COMMENT '教务审核状态' AFTER `submit_to_academic`",
    ),
    (
        "academic_audit_reply",
        "ALTER TABLE `review_vote` ADD COLUMN `academic_audit_reply` longtext "
        "COMMENT '教务审核意见' AFTER `academic_audit_status`",
    ),
]


def column_exists(cur, name: str) -> bool:
    cur.execute(
        "SELECT COUNT(*) FROM information_schema.COLUMNS "
        "WHERE TABLE_SCHEMA=%s AND TABLE_NAME='review_vote' AND COLUMN_NAME=%s",
        (DB["database"], name),
    )
    return cur.fetchone()[0] > 0


def main():
    conn = pymysql.connect(**DB)
    cur = conn.cursor()
    for col, sql in MIGRATIONS:
        if column_exists(cur, col):
            print(f"skip {col} (exists)")
            continue
        cur.execute(sql)
        print(f"added {col}")
    cur.execute(
        "UPDATE `review_vote` SET `submit_to_academic`='否', `academic_audit_status`='无需审核' "
        "WHERE `submit_to_academic` IS NULL OR `academic_audit_status` IS NULL"
    )
    cur.execute(
        "UPDATE `review_vote` SET `vote_status`='已截止' "
        "WHERE `termination_deadline` IS NOT NULL AND `termination_deadline` < NOW() "
        "AND (`vote_status` IS NULL OR `vote_status`='进行中')"
    )
    conn.commit()
    cur.execute("SHOW COLUMNS FROM review_vote")
    print("columns:", [r[0] for r in cur.fetchall()])
    conn.close()
    print("done")


if __name__ == "__main__":
    main()

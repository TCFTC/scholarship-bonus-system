# XXL-JOB 定时任务（部署说明）

> 论文中的任务说明与模块对应见 [../论文/XXL-JOB与功能模块.md](../论文/XXL-JOB与功能模块.md)。

## 架构

- **调度中心**：`xxl-job-admin`（默认 `http://127.0.0.1:8088/xxl-job-admin`）
- **执行器**：本 Spring Boot 应用，`appname=scholarship-executor`，端口 `9999`

## 快速启动

### 1. 初始化数据库

在 MySQL 中依次执行：

```sql
source db/xxl_job_tables.sql;
source db/xxl_job_preset_tasks.sql;
source db/migrate_review_vote_status.sql;
```

### 2. 启动调度中心（Docker）

**本地开发**（后端 `mvn spring-boot:run`，MySQL 在宿主机 3306）：

```bash
docker compose -f docker-compose.xxl.yml up -d
```

**全栈 Docker**（`docker compose --profile full up -d` 时，调度中心随 mysql 一起启动）。

> 仅执行 `docker compose up -d` 且未加 `--profile full` 时，**不会**启动 xxl-job-admin。

### 3. 启动本应用

```bash
mvn spring-boot:run
```

执行器会自动注册到调度中心。

### 4. 登录调度中心

- 地址：http://127.0.0.1:8088/xxl-job-admin  
- 账号：`admin` / `123456`  
- 菜单 **执行器管理** 中应看到 `scholarship-executor`（自动注册）  
- **任务管理** 中已预置 8 个任务（见下表），确认状态为 **运行**

## 预置任务

| JobHandler | 说明 | Cron |
|------------|------|------|
| `reviewVoteExpireJob` | 评议投票过终止期限 → 标记「已截止」并通知 | 每天 01:00 |
| `applicationPendingRemindJob` | 待审申请超过 3 天 → 催办辅导员 | 工作日 09:00 |
| `objectionPendingRemindJob` | 待审异议超过 3 天 → 催办辅导员 | 工作日 09:30 |
| `reviewVoteAcademicRemindJob` | 待教务审核的评议投票 → 催办教务 | 工作日 10:00 |
| `evaluationPendingRemindJob` | 待审核评定结果 → 催办教务 | 工作日 10:30 |
| `bonusDistributionRemindJob` | 计划发放日已到且待发放 → 提醒学生/管理员 | 工作日 11:00 |
| `systemNoticeCleanJob` | 清理 90 天前已读系统通知 | 每周日 03:00 |
| `dailyStatisticsJob` | 业务数据统计快照（写应用日志） | 每天 00:10 |

## 配置项（application.yml / 环境变量）

| 配置 | 环境变量 | 默认值 |
|------|----------|--------|
| 是否启用 | `XXL_JOB_ENABLED` | `true` |
| 调度中心地址 | `XXL_JOB_ADMIN_ADDRESSES` | `http://127.0.0.1:8088/xxl-job-admin` |
| AccessToken | `XXL_JOB_ACCESS_TOKEN` | `scholarship_xxl_token` |
| 执行器 AppName | `XXL_JOB_EXECUTOR_APPNAME` | `scholarship-executor` |
| 执行器端口 | `XXL_JOB_EXECUTOR_PORT` | `9999` |

关闭 XXL-JOB：`XXL_JOB_ENABLED=false`

## 手动触发

调度中心 → 任务管理 → 选择任务 → **执行一次**。

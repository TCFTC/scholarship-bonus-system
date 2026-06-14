# XXL-JOB 定时任务与功能模块（论文替换稿）

> 以下内容均对应仓库中已实现代码：`XxlJobConfig`、`ScholarshipXxlJobHandler`、`ScholarshipJobService`、`db/xxl_job_preset_tasks.sql`。可直接写入论文「系统实现」或「关键技术」小节。

---

## 1. 为什么使用 XXL-JOB

奖助学金业务存在**截止日自动关闭、待办超时催办、历史通知清理、运营数据统计**等需求，若仅用 Spring `@Scheduled` 难以在多台应用实例间统一调度，也无法在管理界面查看执行日志。本系统引入 **XXL-JOB 2.4.1**：

- **调度中心**（`xxl-job-admin`）：配置 Cron、手动触发、查看执行日志  
- **执行器**（本 Spring Boot 应用）：`appname=scholarship-executor`，端口 `9999`，通过 `@XxlJob` 注册 8 个任务 Handler  

任务执行后通过 `JobNoticeHelper` 写入 `systemnotice` 表，并经 RabbitMQ/WebSocket 推送给对应角色，与页面内「消息通知」模块一致。

---

## 2. 架构说明（论文可用段落）

系统采用「调度中心 + 业务执行器」分离架构。调度中心独立部署（Docker 镜像 `xuxueli/xxl-job-admin:2.4.1`），业务库 `xxl_job` 存储任务配置与执行日志；奖助学金应用启动时注册为执行器 `scholarship-executor`，扫描 `ScholarshipXxlJobHandler` 中带 `@XxlJob` 注解的方法。调度中心按 Cron 触发后，通过 HTTP 调用执行器，执行器在 `ScholarshipJobService` 中完成查询、状态更新与通知下发，并将结果回传调度中心。

配置项见 `application.yml` 中 `xxl.job.*`，可通过环境变量 `XXL_JOB_ENABLED`、`XXL_JOB_ADMIN_ADDRESSES` 等开关与寻址。

---

## 3. 定时任务一览（8 个，均有代码实现）

| 序号 | JobHandler | 任务说明 | Cron | 涉及数据表 |
|:----:|------------|----------|------|------------|
| 1 | `reviewVoteExpireJob` | `termination_deadline` 已过期且状态为「进行中」的评议，批量改为「已截止」，并通知辅导员、参评学生 | 每天 01:00 | `review_vote`、`systemnotice` |
| 2 | `applicationPendingRemindJob` | `audit_status` 为「未审批」或「初审」，且申请时间超过 3 天的记录，向辅导员发送催办通知 | 工作日 09:00 | `application_info`、`systemnotice` |
| 3 | `objectionPendingRemindJob` | `audit_status` 为「未审批」且申诉时间超过 3 天的异议，向对应辅导员催办 | 工作日 09:30 | `objection_info`、`systemnotice` |
| 4 | `reviewVoteAcademicRemindJob` | `submit_to_academic=是` 且 `academic_audit_status=待教务审核` 的评议，向教务角色催办 | 工作日 10:00 | `review_vote`、`systemnotice` |
| 5 | `evaluationPendingRemindJob` | `audit_status` 为空或「待审核」的评定结果，向教务催办 | 工作日 10:30 | `evaluation_result`、`systemnotice` |
| 6 | `bonusDistributionRemindJob` | `status=待发放` 且 `distribute_date` 已到计划发放日的记录：银行卡未填则提醒学生；并提醒管理员跟进 | 工作日 11:00 | `bonus_distribution`、`systemnotice` |
| 7 | `systemNoticeCleanJob` | 删除 `is_read=1` 且 `add_time` 早于 90 天的系统通知 | 每周日 03:00 | `systemnotice` |
| 8 | `dailyStatisticsJob` | 统计申请总量/待审量、进行中评议、待审评定、未读通知、待审异议、待发放奖金等，写入应用日志（可扩展监控） | 每天 00:10 | 多表只读统计 |

> **依赖脚本**：评议截止任务依赖 `review_vote.vote_status` 字段，需执行 `db/migrate_review_vote_status.sql`（与 `docs/XXL-JOB.md` 说明一致）。

---

## 4. 各角色功能模块与 XXL-JOB 对应关系

### 4.1 学生端（6 个二级模块）

| 二级模块 | 是否由 XXL-JOB 驱动 | 说明 |
|----------|----------------------|------|
| 奖助学金申报 | **间接** | 不代替学生提交；`applicationPendingRemindJob` 催促辅导员处理超时未审申请 |
| 班级评议参与 | **是** | `reviewVoteExpireJob` 在截止后自动关闭投票并通知学生 |
| 学业成绩查询 | 否 | 成绩由辅导员/教务维护，无定时任务 |
| 公告与异议 | **是** | `objectionPendingRemindJob` 催促辅导员处理超时异议；`systemNoticeCleanJob` 清理已读通知 |
| 个人账户与消息 | **是** | 各催办/截止任务均写入 `systemnotice`；`systemNoticeCleanJob` 定期清理 |
| 智能服务（AI 助手） | 否 | 对话为实时请求，非定时批处理 |

### 4.2 辅导员端（6 个二级模块）

| 二级模块 | 是否由 XXL-JOB 驱动 | 说明 |
|----------|----------------------|------|
| 所辖学生与学业管理 | 否 | 手工录入/导入成绩与排名 |
| 奖助学金申请初审 | **是** | `applicationPendingRemindJob` 对待审/初审超时申请催办 |
| 班级评议组织 | **是** | `reviewVoteExpireJob` 自动截止；`reviewVoteAcademicRemindJob` 不直接面向辅导员 |
| 班级日常事务 | 否 | 公告发布为即时操作 |
| 材料审核与异议处理 | **是** | `objectionPendingRemindJob` 催办待审异议 |
| 智能服务 | 否 | 实时 AI 对话 |

### 4.3 教务端（6 个二级模块）

| 二级模块 | 是否由 XXL-JOB 驱动 | 说明 |
|----------|----------------------|------|
| 申请终审 | **间接** | 终审仍由人工在页面操作；超时由 `applicationPendingRemindJob` 先催辅导员 |
| 评议与评定复核 | **是** | `reviewVoteAcademicRemindJob`、`evaluationPendingRemindJob` |
| 全校学业数据 | 否 | 无定时汇总任务 |
| 材料与异议终审 | 否 | 证明材料 AI 审核为接口实时调用 |
| 项目配置与系统运维 | **间接** | `dailyStatisticsJob` 提供运营快照；配置项无定时变更 |
| 智能服务 | 否 | 实时 AI |

### 4.4 管理员端（6 个二级模块）

| 二级模块 | 是否由 XXL-JOB 驱动 | 说明 |
|----------|----------------------|------|
| 系统基础数据 | 否 | 院系、班级等为手工维护 |
| 奖助学金全流程监管 | **间接** | 依赖申请/评议/评定各催办与统计任务 |
| 材料与异议监管 | **间接** | 异议催办见 `objectionPendingRemindJob` |
| 资助项目与发放 | **是** | 终审通过时由业务代码创建 `bonus_distribution`（+15 天计划发放日）；`bonusDistributionRemindJob` 到期提醒 |
| 系统界面与运维 | **是** | `systemNoticeCleanJob`、`dailyStatisticsJob` |
| 智能服务 | 否 | 实时 AI |

---

## 5. 未使用 XXL-JOB 的模块（论文中应如实说明）

以下能力在系统中存在，但**不通过 XXL-JOB** 实现，避免论文夸大：

| 能力 | 实现方式 |
|------|----------|
| 用户登录/注册、短信验证码 | 请求时实时校验（`sms_verification_code`） |
| 奖助学金申请提交、多级审核流转 | `ApplicationInfoController` 同步接口 + RabbitMQ 异步通知 |
| 投票、评定提交 | 前端即时调用 REST API |
| AI 智能助手、政策 RAG | `AIChatServiceImpl` 实时对话 |
| AI 证明材料审核 | `CertificateMaterialController.doAiReview` 按需 OCR+大模型 |
| 智能筛查 | `SmartScreeningController.runScreening` 手动/接口触发 |
| 文件上传 MinIO | `FileController` 同步上传 |
| 奖金发放状态手工变更 | `BonusDistributionController` 管理端维护 |

---

## 6. 论文示例：单任务实现描述（评议截止）

评议投票模块在辅导员设置 `termination_deadline` 后，需到期自动关闭。系统注册 XXL-JOB 任务 `reviewVoteExpireJob`，每日凌晨 1 点执行。执行器查询 `review_vote` 表中截止时间早于当前时刻且 `vote_status` 为「进行中」的记录，批量更新为「已截止」，并调用 `JobNoticeHelper.publish` 向辅导员账号与参评学号分别写入系统通知，同时经消息队列推送 WebSocket，保证学生端「个人账户与消息」模块能及时看到结果。

核心逻辑位于 `ScholarshipJobService.closeExpiredReviewVotes()`，入口为 `ScholarshipXxlJobHandler.reviewVoteExpireJob()`。

---

## 7. 论文示例：单任务实现描述（奖金发放提醒）

教务终审通过时，`ApplicationInfoController` 自动插入 `bonus_distribution` 记录，`status` 置为「待发放」，`distribute_date` 为当前日期加 15 天。任务 `bonusDistributionRemindJob` 在工作日上午 11 点扫描计划发放日已到且仍为待发放的记录：若 `bank_card_no` 为空则通知学生补充银行卡信息；并向管理员角色（`target_role=users`）发送跟进提醒。该任务与页面「资助项目与发放」模块的业务规则一致，非虚构功能。

---

## 8. 部署与论文附图建议

- 架构图：调度中心 ↔ 执行器 ↔ MySQL（业务库 + `xxl_job` 库）  
- 截图：XXL-JOB 管理台「任务管理」列表（8 条任务均为运行状态）  
- 截图：某次 `reviewVoteExpireJob` 执行日志（显示处理条数）  

初始化 SQL：`db/xxl_job_tables.sql`、`db/xxl_job_preset_tasks.sql`、`db/migrate_review_vote_status.sql`。  
部署步骤详见 [XXL-JOB部署说明.md](../开发/XXL-JOB部署说明.md)。

package com.yb.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.BonusDistributionEntity;
import com.yb.entity.EvaluationResultEntity;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.entity.ReviewVoteEntity;
import com.yb.entity.SystemnoticeEntity;
import com.yb.enums.AuditStatus;
import com.yb.service.ApplicationInfoService;
import com.yb.service.BonusDistributionService;
import com.yb.service.EvaluationResultService;
import com.yb.service.ObjectionInfoService;
import com.yb.service.ReviewVoteService;
import com.yb.service.SystemnoticeService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScholarshipJobService {

    private static final Logger log = LoggerFactory.getLogger(ScholarshipJobService.class);

    private static final String VOTE_ACTIVE = "进行中";
    private static final String VOTE_CLOSED = "已截止";
    private static final String SUBMIT_YES = "是";
    private static final String STATUS_PENDING = "待教务审核";
    private static final String EVAL_PENDING = "待审核";
    private static final String BONUS_PENDING = "待发放";

    private final ReviewVoteService reviewVoteService;
    private final ApplicationInfoService applicationInfoService;
    private final EvaluationResultService evaluationResultService;
    private final ObjectionInfoService objectionInfoService;
    private final BonusDistributionService bonusDistributionService;
    private final SystemnoticeService systemnoticeService;
    private final JobNoticeHelper jobNoticeHelper;
    private final SmartScreeningJobService smartScreeningJobService;
    private final ComprehensiveRankingJobService comprehensiveRankingJobService;

    public ScholarshipJobService(ReviewVoteService reviewVoteService,
                                 ApplicationInfoService applicationInfoService,
                                 EvaluationResultService evaluationResultService,
                                 ObjectionInfoService objectionInfoService,
                                 BonusDistributionService bonusDistributionService,
                                 SystemnoticeService systemnoticeService,
                                 JobNoticeHelper jobNoticeHelper,
                                 SmartScreeningJobService smartScreeningJobService,
                                 ComprehensiveRankingJobService comprehensiveRankingJobService) {
        this.reviewVoteService = reviewVoteService;
        this.applicationInfoService = applicationInfoService;
        this.evaluationResultService = evaluationResultService;
        this.objectionInfoService = objectionInfoService;
        this.bonusDistributionService = bonusDistributionService;
        this.systemnoticeService = systemnoticeService;
        this.jobNoticeHelper = jobNoticeHelper;
        this.smartScreeningJobService = smartScreeningJobService;
        this.comprehensiveRankingJobService = comprehensiveRankingJobService;
    }

    /**
     * 评议投票已过终止期限 → 标记已截止并通知辅导员、参评学生
     */
    public int closeExpiredReviewVotes() {
        Date now = new Date();
        List<ReviewVoteEntity> expired = reviewVoteService.list(new QueryWrapper<ReviewVoteEntity>()
                .isNotNull("termination_deadline")
                .lt("termination_deadline", now)
                .and(w -> w.isNull("vote_status").or().eq("vote_status", VOTE_ACTIVE)));

        int count = 0;
        for (ReviewVoteEntity vote : expired) {
            vote.setVoteStatus(VOTE_CLOSED);
            reviewVoteService.updateById(vote);

            String title = "评议投票已截止";
            String content = String.format("「%s」已于 %tF %tT 截止投票，当前票数 %d。",
                    vote.getTitle(), vote.getTerminationDeadline(), vote.getTerminationDeadline(),
                    vote.getVoteCount() != null ? vote.getVoteCount() : 0);

            if (StringUtils.isNotBlank(vote.getCounselorAccount())) {
                jobNoticeHelper.publish("counselor", vote.getCounselorAccount(), title, content);
            }
            if (StringUtils.isNotBlank(vote.getStudentNo())) {
                jobNoticeHelper.publish("student", vote.getStudentNo(), title, content);
            }
            count++;
        }
        log.info("评议投票截止处理完成，共 {} 条", count);
        return count;
    }

    /**
     * 超过 3 天未进入下一审核环节的申请 → 催办辅导员
     */
    public int remindPendingApplications() {
        Date threshold = daysAgo(3);
        List<ApplicationInfoEntity> pending = applicationInfoService.list(new QueryWrapper<ApplicationInfoEntity>()
                .in("audit_status", AuditStatus.未审批.getLabel(), AuditStatus.初审.getLabel())
                .and(w -> w.le("application_time", threshold).or().le("add_time", threshold)));

        int count = 0;
        for (ApplicationInfoEntity app : pending) {
            String title = "奖助学金申请待审核提醒";
            String content = String.format("学生 %s（%s）的申请「%s」已停留「%s」超过 3 天，请及时处理。",
                    app.getStudentName(), app.getStudentNo(), app.getBusinessName(), app.getAuditStatus());
            jobNoticeHelper.publish("counselor", null, title, content);
            count++;
        }
        log.info("待审申请催办完成，共 {} 条", count);
        return count;
    }

    /**
     * 提交教务且仍待审核的评议投票 → 催办教务
     */
    public int remindAcademicReviewVotes() {
        List<ReviewVoteEntity> pending = reviewVoteService.list(new QueryWrapper<ReviewVoteEntity>()
                .eq("submit_to_academic", SUBMIT_YES)
                .eq("academic_audit_status", STATUS_PENDING)
                .and(w -> w.isNull("vote_status").or().eq("vote_status", VOTE_ACTIVE)));

        int count = 0;
        for (ReviewVoteEntity vote : pending) {
            String title = "评议投票待教务审核";
            String content = String.format("「%s」（学生 %s）已提交教务审核，请尽快处理。",
                    vote.getTitle(), vote.getStudentName());
            jobNoticeHelper.publish("academic_affairs", null, title, content);
            count++;
        }
        log.info("评议投票教务催办完成，共 {} 条", count);
        return count;
    }

    /**
     * 评定结果待审核 → 催办教务
     */
    public int remindPendingEvaluations() {
        List<EvaluationResultEntity> pending = evaluationResultService.list(new QueryWrapper<EvaluationResultEntity>()
                .and(w -> w.eq("audit_status", EVAL_PENDING)
                        .or().isNull("audit_status")
                        .or().eq("audit_status", "")));

        int count = 0;
        for (EvaluationResultEntity ev : pending) {
            String title = "评定结果待审核提醒";
            String content = String.format("评定结果「%s」（%s）待审核，请登录系统处理。",
                    ev.getTitle(), ev.getStudentName());
            jobNoticeHelper.publish("academic_affairs", null, title, content);
            count++;
        }
        log.info("评定结果催办完成，共 {} 条", count);
        return count;
    }

    /**
     * 超过 3 天未审核的异议 → 催办辅导员
     */
    public int remindPendingObjections() {
        Date threshold = daysAgo(3);
        List<ObjectionInfoEntity> pending = objectionInfoService.list(new QueryWrapper<ObjectionInfoEntity>()
                .eq("audit_status", AuditStatus.未审批.getLabel())
                .and(w -> w.le("appeal_time", threshold).or().le("add_time", threshold)));

        int count = 0;
        for (ObjectionInfoEntity obj : pending) {
            String title = "异议申诉待审核提醒";
            String content = String.format("学生 %s（%s）的异议「%s」已停留「%s」超过 3 天，请及时处理。",
                    obj.getStudentName(), obj.getStudentNo(), obj.getTitle(), obj.getAuditStatus());
            String target = StringUtils.isNotBlank(obj.getCounselorAccount())
                    ? obj.getCounselorAccount() : null;
            jobNoticeHelper.publish("counselor", target, title, content);
            count++;
        }
        log.info("待审异议催办完成，共 {} 条", count);
        return count;
    }

    /**
     * 计划发放日已到且仍为「待发放」→ 提醒学生补银行卡、提醒教务跟进
     */
    public int remindBonusDistribution() {
        Date todayEnd = endOfToday();
        List<BonusDistributionEntity> due = bonusDistributionService.list(new QueryWrapper<BonusDistributionEntity>()
                .eq("status", BONUS_PENDING)
                .le("distribute_date", todayEnd));

        int count = 0;
        for (BonusDistributionEntity bonus : due) {
            if (StringUtils.isBlank(bonus.getBankCardNo())) {
                String studentTitle = "奖金发放信息待补充";
                String studentContent = String.format("您的「%s」奖金（%.2f 元）已到计划发放日，请在「奖金发放」页面补充银行卡号、开户银行、持卡人姓名。",
                        bonus.getBonusName(), bonus.getBonusAmount() != null ? bonus.getBonusAmount() : 0.0);
                jobNoticeHelper.publish("student", bonus.getStudentNo(), studentTitle, studentContent);
            }
            String academicTitle = "奖金发放待处理";
            String academicContent = String.format("学生 %s（%s）的「%s」计划发放日为 %tF，当前状态为「%s」，请登录系统处理。",
                    bonus.getStudentName(), bonus.getStudentNo(), bonus.getBonusName(),
                    bonus.getDistributeDate(), bonus.getStatus());
            jobNoticeHelper.publish("academic_affairs", null, academicTitle, academicContent);
            count++;
        }
        log.info("奖金发放到期提醒完成，共 {} 条", count);
        return count;
    }

    /**
     * 清理 90 天前已读的系统通知
     */
    public int cleanReadNotices() {
        Date threshold = daysAgo(90);
        int removed = systemnoticeService.getBaseMapper().delete(new QueryWrapper<SystemnoticeEntity>()
                .eq("is_read", 1)
                .lt("add_time", threshold));
        log.info("已读系统通知清理完成，删除 {} 条", removed);
        return removed;
    }

    /**
     * 智能筛查：全量学生筛查并写入 screening_result
     */
    public Map<String, Object> runSmartScreening() {
        return smartScreeningJobService.runFullScreening();
    }

    /**
     * 综合排名：汇总全部考试成绩，按班级计算平均分并排序
     */
    public Map<String, Object> runComprehensiveRanking() {
        return comprehensiveRankingJobService.runFullRanking();
    }

    /**
     * 统计核心业务数据量并写入日志（可扩展对接监控）
     */
    public Map<String, Long> dailyStatistics() {
        Map<String, Long> stats = new LinkedHashMap<>();
        safeCount(stats, "applicationTotal", () -> applicationInfoService.count());
        safeCount(stats, "applicationPending", () -> applicationInfoService.count(new QueryWrapper<ApplicationInfoEntity>()
                .in("audit_status", AuditStatus.未审批.getLabel(), AuditStatus.初审.getLabel())));
        safeCount(stats, "reviewVoteActive", () -> reviewVoteService.count(new QueryWrapper<ReviewVoteEntity>()
                .and(w -> w.isNull("vote_status").or().eq("vote_status", VOTE_ACTIVE))));
        safeCount(stats, "reviewVoteExpired", () -> reviewVoteService.count(new QueryWrapper<ReviewVoteEntity>()
                .eq("vote_status", VOTE_CLOSED)));
        safeCount(stats, "evaluationPending", () -> evaluationResultService.count(new QueryWrapper<EvaluationResultEntity>()
                .and(w -> w.eq("audit_status", EVAL_PENDING).or().isNull("audit_status").or().eq("audit_status", ""))));
        safeCount(stats, "unreadNotice", () -> systemnoticeService.count(new QueryWrapper<SystemnoticeEntity>()
                .eq("is_read", 0)));
        safeCount(stats, "objectionPending", () -> objectionInfoService.count(new QueryWrapper<ObjectionInfoEntity>()
                .eq("audit_status", AuditStatus.未审批.getLabel())));
        safeCount(stats, "bonusPending", () -> bonusDistributionService.count(new QueryWrapper<BonusDistributionEntity>()
                .eq("status", BONUS_PENDING)));
        log.info("每日业务统计: {}", stats);
        return stats;
    }

    private interface CountSupplier {
        long count();
    }

    private void safeCount(Map<String, Long> stats, String key, CountSupplier supplier) {
        try {
            stats.put(key, supplier.count());
        } catch (Exception e) {
            log.warn("统计项 {} 失败: {}", key, e.getMessage());
            stats.put(key, -1L);
        }
    }

    private static Date daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -days);
        return cal.getTime();
    }

    private static Date endOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}

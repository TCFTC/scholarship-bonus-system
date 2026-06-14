package com.yb.job.handler;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import com.yb.job.ScholarshipJobService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 奖助学金系统 XXL-JOB 任务入口（JobHandler 名称需与调度中心配置一致）
 */
@Component
@ConditionalOnProperty(prefix = "xxl.job", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ScholarshipXxlJobHandler {

    private final ScholarshipJobService scholarshipJobService;

    public ScholarshipXxlJobHandler(ScholarshipJobService scholarshipJobService) {
        this.scholarshipJobService = scholarshipJobService;
    }

    /** 评议投票截止：标记已截止并通知 */
    @XxlJob("reviewVoteExpireJob")
    public void reviewVoteExpireJob() {
        int n = scholarshipJobService.closeExpiredReviewVotes();
        XxlJobHelper.log("已截止评议投票 {} 条", n);
        XxlJobHelper.handleSuccess("已截止 " + n + " 条");
    }

    /** 待审申请超过 3 天催办辅导员 */
    @XxlJob("applicationPendingRemindJob")
    public void applicationPendingRemindJob() {
        int n = scholarshipJobService.remindPendingApplications();
        XxlJobHelper.log("催办待审申请 {} 条", n);
        XxlJobHelper.handleSuccess("催办 " + n + " 条");
    }

    /** 待审异议超过 3 天催办辅导员 */
    @XxlJob("objectionPendingRemindJob")
    public void objectionPendingRemindJob() {
        int n = scholarshipJobService.remindPendingObjections();
        XxlJobHelper.log("催办待审异议 {} 条", n);
        XxlJobHelper.handleSuccess("催办 " + n + " 条");
    }

    /** 待教务审核的评议投票催办 */
    @XxlJob("reviewVoteAcademicRemindJob")
    public void reviewVoteAcademicRemindJob() {
        int n = scholarshipJobService.remindAcademicReviewVotes();
        XxlJobHelper.log("催办教务评议投票 {} 条", n);
        XxlJobHelper.handleSuccess("催办 " + n + " 条");
    }

    /** 待审核评定结果催办教务 */
    @XxlJob("evaluationPendingRemindJob")
    public void evaluationPendingRemindJob() {
        int n = scholarshipJobService.remindPendingEvaluations();
        XxlJobHelper.log("催办待审评定结果 {} 条", n);
        XxlJobHelper.handleSuccess("催办 " + n + " 条");
    }

    /** 计划发放日已到且待发放 → 提醒学生/管理员 */
    @XxlJob("bonusDistributionRemindJob")
    public void bonusDistributionRemindJob() {
        int n = scholarshipJobService.remindBonusDistribution();
        XxlJobHelper.log("奖金发放到期提醒 {} 条", n);
        XxlJobHelper.handleSuccess("提醒 " + n + " 条");
    }

    /** 清理 90 天前已读通知 */
    @XxlJob("systemNoticeCleanJob")
    public void systemNoticeCleanJob() {
        int n = scholarshipJobService.cleanReadNotices();
        XxlJobHelper.log("清理已读通知 {} 条", n);
        XxlJobHelper.handleSuccess("清理 " + n + " 条");
    }

    /** 每日业务统计快照 */
    @XxlJob("dailyStatisticsJob")
    public void dailyStatisticsJob() {
        Map<String, Long> stats = scholarshipJobService.dailyStatistics();
        String summary = stats.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
        XxlJobHelper.log("统计: {}", summary);
        XxlJobHelper.handleSuccess(summary);
    }

    /** 智能筛查：每天凌晨刷新 screening_result */
    @XxlJob("smartScreeningJob")
    public void smartScreeningJob() {
        Map<String, Object> summary = scholarshipJobService.runSmartScreening();
        String msg = String.format("筛查 %s 人，合格 %s，不合格 %s",
                summary.get("totalCount"), summary.get("passCount"), summary.get("failCount"));
        XxlJobHelper.log(msg);
        XxlJobHelper.handleSuccess(msg);
    }

    /** 综合排名：每天凌晨汇总全部考试成绩并生成排名 */
    @XxlJob("comprehensiveRankingJob")
    public void comprehensiveRankingJob() {
        Map<String, Object> summary = scholarshipJobService.runComprehensiveRanking();
        String msg = String.format("成绩 %s 条，学生 %s 人，写入排名 %s 条",
                summary.get("examCount"), summary.get("studentCount"), summary.get("savedCount"));
        XxlJobHelper.log(msg);
        XxlJobHelper.handleSuccess(msg);
    }
}

package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.CounselorEntity;
import com.yb.entity.ReviewVoteEntity;
import com.yb.entity.SystemnoticeEntity;
import com.yb.entity.VoteInfoEntity;
import com.yb.entity.view.ReviewVoteView;
import com.yb.service.CounselorService;
import com.yb.service.ReviewVoteService;
import com.yb.service.SystemnoticeService;
import com.yb.service.VoteInfoService;
import com.yb.utils.*;

@RestController
@RequestMapping("/reviewVote")
public class ReviewVoteController extends BaseController<ReviewVoteEntity, ReviewVoteService> {

    private static final Logger logger = LoggerFactory.getLogger(ReviewVoteController.class);

    private static final String SUBMIT_YES = "是";
    private static final String STATUS_PENDING = "待教务审核";
    private static final String STATUS_FINAL = "终审";
    private static final String STATUS_REJECT = "未通过";

    @Autowired
    private ReviewVoteService pingyitoupiaoService;

    @Autowired
    private VoteInfoService toupiaoxinxiService;

    @Autowired
    private SystemnoticeService systemnoticeService;

    @Autowired
    private ApplicationMessageProducer messageProducer;

    @Autowired
    private CounselorService counselorService;

    private void addSystemNotice(String targetRole, String targetUserId, String title, String content) {
        SystemnoticeEntity notice = new SystemnoticeEntity();
        notice.setTargetRole(targetRole);
        notice.setTargetUserId(targetUserId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setStatus("active");
        notice.setIsRead(0);
        notice.setAddTime(new Date());
        notice.setPublishDate(new Date());
        systemnoticeService.save(notice);
        if (StringUtils.isNotBlank(targetUserId)) {
            messageProducer.sendSystemNoticeToUser(targetRole, targetUserId, title, content);
        } else {
            messageProducer.sendSystemNotice(targetRole, title, content);
        }
    }

    private void fillCounselorFromSession(ReviewVoteEntity entity, HttpServletRequest request) {
        if (!"counselor".equals(SessionUtil.getTableName(request))) {
            return;
        }
        String account = SessionUtil.getUsername(request);
        if (StringUtils.isBlank(account)) {
            return;
        }
        entity.setCounselorAccount(account);
        if (StringUtils.isBlank(entity.getCounselorName())) {
            CounselorEntity counselor = counselorService.getOne(
                    new QueryWrapper<CounselorEntity>().eq("counselor_account", account).last("LIMIT 1"));
            if (counselor != null) {
                entity.setCounselorName(counselor.getCounselorName());
            }
        }
    }

    private void normalizeDefaults(ReviewVoteEntity entity) {
        if (entity.getVoteCount() == null) {
            entity.setVoteCount(0);
        }
        if (entity.getDiscussCount() == null) {
            entity.setDiscussCount(0);
        }
        if (StringUtils.isBlank(entity.getVoteStatus())) {
            entity.setVoteStatus("进行中");
        }
        if (entity.getPublishTime() == null) {
            entity.setPublishTime(new Date());
        }
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
    }

    /**
     * 核心分支：提交教务审核=是 → 待教务审核并通知教务；=否 → 辅导员终审完成并仅通知学生
     */
    private void applySubmitToAcademicChoice(ReviewVoteEntity entity, boolean sendNotice) {
        String before = entity.getAcademicAuditStatus();
        if (SUBMIT_YES.equals(entity.getSubmitToAcademic())) {
            entity.setAcademicAuditStatus(STATUS_PENDING);
            if (sendNotice && !STATUS_PENDING.equals(before)) {
                String title = "评议投票待审核";
                String content = String.format("辅导员已提交评议投票【%s】（学生：%s），请尽快审核。",
                        StringUtils.defaultString(entity.getTitle(), "未命名"),
                        StringUtils.defaultString(entity.getStudentName(), entity.getStudentNo()));
                addSystemNotice("academic_affairs", null, title, content);
            }
        } else {
            if (StringUtils.isBlank(entity.getSubmitToAcademic())) {
                entity.setSubmitToAcademic("否");
            }
            entity.setAcademicAuditStatus(STATUS_FINAL);
            if (sendNotice && !STATUS_FINAL.equals(before)) {
                notifyStudentCounselorFinalized(entity);
            }
        }
    }

    /** 不提交教务：辅导员审批完成，仅通知学生 */
    private void notifyStudentCounselorFinalized(ReviewVoteEntity entity) {
        String title = "评议投票审批结果";
        String content = String.format("评议投票【%s】辅导员已审批完成，审批状态为终审。",
                StringUtils.defaultString(entity.getTitle(), "未命名"));
        if (StringUtils.isNotBlank(entity.getStudentNo())) {
            addSystemNotice("student", entity.getStudentNo(), title, content);
        }
    }

    private void notifyAfterAcademicAudit(ReviewVoteEntity entity, String resultStatus, String auditReply) {
        String title = "评议投票审核结果";
        boolean passed = STATUS_FINAL.equals(resultStatus);
        String resultLabel = passed ? "通过（终审）" : "未通过";
        String base = String.format("评议投票【%s】教务已审核%s。", entity.getTitle(), resultLabel);
        if (StringUtils.isNotBlank(auditReply)) {
            base += "意见：" + auditReply;
        }
        if (StringUtils.isNotBlank(entity.getCounselorAccount())) {
            addSystemNotice("counselor", entity.getCounselorAccount(), title, base);
        }
        if (StringUtils.isNotBlank(entity.getStudentNo())) {
            addSystemNotice("student", entity.getStudentNo(), title, base);
        }
    }

    private boolean isFinalizedStatus(String status) {
        return STATUS_FINAL.equals(status) || STATUS_REJECT.equals(status);
    }

    @Override
    protected String getTableName() {
        return "review_vote";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ReviewVoteEntity pingyitoupiao,
            HttpServletRequest request) {
        String tableName = SessionUtil.getTableName(request);
        if ("student".equals(tableName)) {
            pingyitoupiao.setStudentNo(SessionUtil.getUsername(request));
        }
        if ("counselor".equals(tableName)) {
            pingyitoupiao.setCounselorAccount(SessionUtil.getUsername(request));
        }
        QueryWrapper<ReviewVoteEntity> ew = new QueryWrapper<>();
        PageUtils page = pingyitoupiaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, pingyitoupiao), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ReviewVoteEntity pingyitoupiao,
            @RequestParam(required = false) Double piaoshustart,
            @RequestParam(required = false) Double piaoshuend,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date publishTimestart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date publishTimeend,
            @RequestParam(required = false) Double discussCountstart,
            @RequestParam(required = false) Double discussCountend,
            HttpServletRequest request) {
        QueryWrapper<ReviewVoteEntity> ew = new QueryWrapper<>();
        if (piaoshustart != null) ew.ge("vote_count", piaoshustart);
        if (piaoshuend != null) ew.le("vote_count", piaoshuend);
        if (publishTimestart != null) ew.ge("publish_time", publishTimestart);
        if (publishTimeend != null) ew.le("publish_time", publishTimeend);
        if (discussCountstart != null) ew.ge("discuss_count", discussCountstart);
        if (discussCountend != null) ew.le("discuss_count", discussCountend);
        PageUtils page = pingyitoupiaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, pingyitoupiao), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ReviewVoteEntity pingyitoupiao) {
        QueryWrapper<ReviewVoteEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(pingyitoupiao, "review_vote"));
        return R.ok().put("data", pingyitoupiaoService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ReviewVoteEntity pingyitoupiao) {
        QueryWrapper<ReviewVoteEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(pingyitoupiao, "review_vote"));
        ReviewVoteView view = pingyitoupiaoService.selectView(ew);
        return R.ok("查询评议投票成功").put("data", view);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增评议投票")
    public R save(@RequestBody ReviewVoteEntity entity, HttpServletRequest request) {
        String roleTable = SessionUtil.getTableName(request);
        if ("academic_affairs".equals(roleTable)) {
            return R.error("教务无权新增评议投票");
        }
        fillCounselorFromSession(entity, request);
        normalizeDefaults(entity);
        applySubmitToAcademicChoice(entity, true);
        pingyitoupiaoService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增评议投票")
    public R add(@RequestBody ReviewVoteEntity entity, HttpServletRequest request) {
        return save(entity, request);
    }

    @Override
    @RequestMapping("/update")
    @SysLog("修改评议投票")
    public R update(@RequestBody ReviewVoteEntity entity, HttpServletRequest request) {
        ReviewVoteEntity existing = entity.getId() != null ? pingyitoupiaoService.getById(entity.getId()) : null;
        if (existing == null) {
            return R.error("记录不存在");
        }
        if (isFinalizedStatus(existing.getAcademicAuditStatus())) {
            return R.error("审批已结束，不能修改");
        }
        if (STATUS_PENDING.equals(existing.getAcademicAuditStatus())
                && !SUBMIT_YES.equals(entity.getSubmitToAcademic())) {
            return R.error("已提交教务审核，不能改为不提交");
        }
        fillCounselorFromSession(entity, request);
        normalizeDefaults(entity);
        String prevStatus = existing.getAcademicAuditStatus();
        boolean sendNotice = SUBMIT_YES.equals(entity.getSubmitToAcademic())
                ? !STATUS_PENDING.equals(prevStatus)
                : !STATUS_FINAL.equals(prevStatus);
        applySubmitToAcademicChoice(entity, sendNotice);
        pingyitoupiaoService.updateById(entity);
        return R.ok();
    }

    /**
     * 教务批量审核评议投票
     */
    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("教务审核评议投票")
    public R shBatch(@RequestBody Long[] ids,
            @RequestParam(required = false) String auditStatus,
            @RequestParam String auditReply,
            @RequestParam(required = false) String reviewResult) {
        if (ids == null || ids.length == 0) {
            return R.error("请选择要审核的记录");
        }
        String resultStatus = auditStatus;
        if (StringUtils.isBlank(resultStatus) && StringUtils.isNotBlank(reviewResult)) {
            resultStatus = "通过".equals(reviewResult) ? STATUS_FINAL : STATUS_REJECT;
        }
        if (!STATUS_FINAL.equals(resultStatus) && !STATUS_REJECT.equals(resultStatus)) {
            return R.error("审核结果无效");
        }

        List<ReviewVoteEntity> updated = new ArrayList<>();
        for (Long id : ids) {
            ReviewVoteEntity entity = pingyitoupiaoService.getById(id);
            if (entity == null) {
                continue;
            }
            if (!SUBMIT_YES.equals(entity.getSubmitToAcademic())) {
                return R.error("【" + entity.getTitle() + "】未提交教务审核，无需教务审核");
            }
            if (!STATUS_PENDING.equals(entity.getAcademicAuditStatus())) {
                return R.error("【" + entity.getTitle() + "】当前状态不可审核");
            }
            entity.setAcademicAuditStatus(resultStatus);
            entity.setAcademicAuditReply(auditReply);
            pingyitoupiaoService.updateById(entity);
            notifyAfterAcademicAudit(entity, resultStatus, auditReply);
            updated.add(entity);
        }
        if (updated.isEmpty()) {
            return R.error("未找到可审核的记录");
        }
        return R.ok("审核成功，共处理 " + updated.size() + " 条");
    }

    @RequestMapping("/reset")
    @Transactional
    @SysLog("重置评议投票")
    public R reset(@RequestBody Long[] ids, HttpServletRequest request) {
        int totalReset = 0;
        String tableName = SessionUtil.getTableName(request);
        Long sessionUserId = null;
        Object userIdAttr = request.getSession().getAttribute("userId");
        if (userIdAttr != null) {
            sessionUserId = Long.valueOf(userIdAttr.toString());
        }

        for (Long reviewVoteId : ids) {
            ReviewVoteEntity reviewVote = pingyitoupiaoService.getById(reviewVoteId);
            if (reviewVote == null) continue;

            QueryWrapper<VoteInfoEntity> wrapper = new QueryWrapper<>();
            wrapper.eq("cross_ref_id", reviewVoteId);
            if (sessionUserId != null && ("student".equals(tableName) || "counselor".equals(tableName))) {
                wrapper.eq("cross_user_id", sessionUserId);
            }
            List<VoteInfoEntity> voteInfos = toupiaoxinxiService.list(wrapper);

            int resetCount = 0;
            for (VoteInfoEntity vi : voteInfos) {
                toupiaoxinxiService.removeById(vi.getId());
                resetCount++;
            }

            int currentVotes = reviewVote.getVoteCount() != null ? reviewVote.getVoteCount() : 0;
            int newCount = Math.max(0, currentVotes - resetCount);
            reviewVote.setVoteCount(newCount);
            pingyitoupiaoService.updateById(reviewVote);
            totalReset += resetCount;
        }
        return R.ok("重置成功，共清除" + totalReset + "条投票记录，可重新投票");
    }
}

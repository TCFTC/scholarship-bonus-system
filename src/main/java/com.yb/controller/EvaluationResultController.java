package com.yb.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.EvaluationResultEntity;
import com.yb.entity.SystemnoticeEntity;
import com.yb.entity.view.EvaluationResultView;
import com.yb.service.EvaluationResultService;
import com.yb.service.SystemnoticeService;
import com.yb.utils.*;
import org.apache.commons.lang3.StringUtils;

/**
 * 评定结果
 * 后端接口
 */
@RestController
@RequestMapping("/evaluationResult")
public class EvaluationResultController extends BaseController<EvaluationResultEntity, EvaluationResultService> {

    @Autowired
    private EvaluationResultService pingdingjieguoService;

    @Autowired
    private SystemnoticeService systemnoticeService;

    @Autowired
    private ApplicationMessageProducer messageProducer;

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

    @Override
    protected String getTableName() {
        return "evaluation_result";
    }

    private void applyCrossFilters(QueryWrapper<EvaluationResultEntity> ew, Map<String, Object> params) {
        if (params.containsKey("crossrefid")) {
            ew.eq("cross_ref_id", params.get("crossrefid"));
            params.remove("crossrefid");
        }
        if (params.containsKey("crossRefId")) {
            ew.eq("cross_ref_id", params.get("crossRefId"));
            params.remove("crossRefId");
        }
        if (params.containsKey("crossuserid")) {
            ew.eq("cross_user_id", params.get("crossuserid"));
            params.remove("crossuserid");
        }
        if (params.containsKey("crossUserId")) {
            ew.eq("cross_user_id", params.get("crossUserId"));
            params.remove("crossUserId");
        }
    }

    private R rejectDuplicateEvaluation(EvaluationResultEntity entity) {
        if (entity.getCrossRefId() == null) {
            return null;
        }
        QueryWrapper<EvaluationResultEntity> ew = new QueryWrapper<EvaluationResultEntity>()
                .eq("cross_ref_id", entity.getCrossRefId());
        if (entity.getCrossUserId() != null && entity.getCrossUserId() > 0) {
            ew.eq("cross_user_id", entity.getCrossUserId());
        }
        if (pingdingjieguoService.count(ew) > 0) {
            return R.error("该评议投票已提交评定结果，不能重复评定");
        }
        return null;
    }

    private void normalizeEvaluationDefaults(EvaluationResultEntity entity) {
        if (StringUtils.isBlank(entity.getAuditStatus())) {
            entity.setAuditStatus("待审核");
        }
        if (entity.getSubmitTime() == null) {
            entity.setSubmitTime(new Date());
        }
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增评定结果")
    public R save(@RequestBody EvaluationResultEntity entity, HttpServletRequest request) {
        R duplicate = rejectDuplicateEvaluation(entity);
        if (duplicate != null) {
            return duplicate;
        }
        normalizeEvaluationDefaults(entity);
        pingdingjieguoService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增评定结果")
    public R add(@RequestBody EvaluationResultEntity entity, HttpServletRequest request) {
        return save(entity, request);
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, EvaluationResultEntity pingdingjieguo,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            pingdingjieguo.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        if (tableName.equals("counselor")) {
            pingdingjieguo.setCounselorAccount((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<EvaluationResultEntity> ew = new QueryWrapper<>();
        applyCrossFilters(ew, params);
        PageUtils page = pingdingjieguoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, pingdingjieguo), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, EvaluationResultEntity pingdingjieguo,
            @RequestParam(required = false) Double piaoshustart,
            @RequestParam(required = false) Double piaoshuend,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date tijiaoshijianstart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date tijiaoshijianend,
            HttpServletRequest request) {
        QueryWrapper<EvaluationResultEntity> ew = new QueryWrapper<>();
        if (piaoshustart != null) ew.ge("vote_count", piaoshustart);
        if (piaoshuend != null) ew.le("vote_count", piaoshuend);
        if (tijiaoshijianstart != null) ew.ge("submit_time", tijiaoshijianstart);
        if (tijiaoshijianend != null) ew.le("submit_time", tijiaoshijianend);
        PageUtils page = pingdingjieguoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, pingdingjieguo), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(EvaluationResultEntity pingdingjieguo) {
        QueryWrapper<EvaluationResultEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(pingdingjieguo, "evaluation_result"));
        return R.ok().put("data", pingdingjieguoService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(EvaluationResultEntity pingdingjieguo) {
        QueryWrapper<EvaluationResultEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(pingdingjieguo, "evaluation_result"));
        EvaluationResultView view = pingdingjieguoService.selectView(ew);
        return R.ok("查询评定结果成功").put("data", view);
    }

    /**
     * 批量审核
     */
    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核评定结果")
    public R shBatch(@RequestBody Long[] ids, @RequestParam String auditStatus, @RequestParam String auditReply) {
        List<EvaluationResultEntity> list = new ArrayList<>();
        for (Long id : ids) {
            EvaluationResultEntity entity = pingdingjieguoService.getById(id);
            entity.setAuditStatus(auditStatus);
            entity.setAuditReply(auditReply);
            list.add(entity);
            String resultLabel = "是".equals(auditStatus) ? "通过" : "未通过";
            String content = String.format("评定结果【%s】教务已审核%s。", entity.getTitle(), resultLabel);
            if (StringUtils.isNotBlank(auditReply)) {
                content += "意见：" + auditReply;
            }
            if (StringUtils.isNotBlank(entity.getCounselorAccount())) {
                addSystemNotice("counselor", entity.getCounselorAccount(), "评定结果审核通知", content);
            }
            if (StringUtils.isNotBlank(entity.getStudentNo())) {
                addSystemNotice("student", entity.getStudentNo(), "评定结果审核通知", content);
            }
        }
        pingdingjieguoService.updateBatchById(list);
        return R.ok();
    }
}

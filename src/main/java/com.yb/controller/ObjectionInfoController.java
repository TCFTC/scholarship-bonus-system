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
import com.yb.entity.CounselorEntity;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.entity.StudentEntity;
import com.yb.entity.view.ObjectionInfoView;
import com.yb.enums.AuditStatus;
import com.yb.entity.PublicityPeriodEntity;
import com.yb.service.CounselorService;
import com.yb.service.ObjectionInfoService;
import com.yb.service.PublicityPeriodService;
import com.yb.service.StudentService;
import com.yb.utils.ApplicationMessageProducer;
import com.yb.utils.*;
import org.apache.commons.lang3.StringUtils;

/**
 * 异议信息
 * 后端接口
 */
@RestController
@RequestMapping("/objectionInfo")
public class ObjectionInfoController extends BaseController<ObjectionInfoEntity, ObjectionInfoService> {

    @Autowired
    private ObjectionInfoService yiyixinxiService;
    @Autowired
    private CounselorService counselorService;
    @Autowired
    private PublicityPeriodService publicityPeriodService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private ApplicationMessageProducer messageProducer;

    @Override
    protected String getTableName() {
        return "objection_info";
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增异议信息")
    public R save(@RequestBody ObjectionInfoEntity yiyixinxi, HttpServletRequest request) {
        normalizeObjectionDefaults(yiyixinxi, request);
        fillCounselorName(yiyixinxi);
        yiyixinxiService.save(yiyixinxi);
        notifyAfterObjectionSave(yiyixinxi);
        return R.ok().put("data", yiyixinxi.getId());
    }

    @SysLog("新增异议信息")
    @RequestMapping("/add")
    public R add(@RequestBody ObjectionInfoEntity yiyixinxi, HttpServletRequest request) {
        normalizeObjectionDefaults(yiyixinxi, request);
        fillCounselorName(yiyixinxi);
        yiyixinxiService.save(yiyixinxi);
        notifyAfterObjectionSave(yiyixinxi);
        return R.ok().put("data", yiyixinxi.getId());
    }

    private void normalizeObjectionDefaults(ObjectionInfoEntity entity, HttpServletRequest request) {
        normalizeObjectionAuditStatus(entity);
        if (entity.getAuditStatus() == null || entity.getAuditStatus().isEmpty()) {
            entity.setAuditStatus(AuditStatus.未审批.getValue());
        }
        if (entity.getAppealTime() == null) {
            entity.setAppealTime(new Date());
        }
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
        fillStudentFromSession(entity, request);
        resolveCounselorAccount(entity);
        attachPublicityFeedback(entity);
    }

    private void fillStudentFromSession(ObjectionInfoEntity entity, HttpServletRequest request) {
        if (request == null) {
            return;
        }
        String tableName = SessionUtil.getTableName(request);
        if (!"student".equals(tableName)) {
            return;
        }
        String username = SessionUtil.getUsername(request);
        if (StringUtils.isNotBlank(username)) {
            entity.setStudentNo(username);
        }
        if (StringUtils.isBlank(entity.getStudentName()) && StringUtils.isNotBlank(entity.getStudentNo())) {
            StudentEntity student = studentService.getOne(
                    new QueryWrapper<StudentEntity>().eq("student_no", entity.getStudentNo()).last("LIMIT 1"));
            if (student != null) {
                if (StringUtils.isBlank(entity.getStudentName())) {
                    entity.setStudentName(student.getStudentName());
                }
                if (StringUtils.isBlank(entity.getDepartment())) {
                    entity.setDepartment(student.getDepartment());
                }
                if (StringUtils.isBlank(entity.getClassName())) {
                    entity.setClassName(student.getClassName());
                }
                if (StringUtils.isBlank(entity.getAvatar())) {
                    entity.setAvatar(student.getAvatar());
                }
            }
        }
    }

    /** 按班级解析辅导员账号（公示反馈、评议异议共用） */
    private void resolveCounselorAccount(ObjectionInfoEntity entity) {
        if (StringUtils.isNotBlank(entity.getCounselorAccount())) {
            return;
        }
        String className = entity.getClassName();
        if (StringUtils.isBlank(className) && StringUtils.isNotBlank(entity.getStudentNo())) {
            StudentEntity student = studentService.getOne(
                    new QueryWrapper<StudentEntity>().eq("student_no", entity.getStudentNo()).last("LIMIT 1"));
            if (student != null) {
                className = student.getClassName();
                if (StringUtils.isBlank(entity.getClassName())) {
                    entity.setClassName(className);
                }
            }
        }
        if (StringUtils.isNotBlank(className)) {
            CounselorEntity byClass = counselorService.getOne(
                    new QueryWrapper<CounselorEntity>().eq("class_name", className).last("LIMIT 1"));
            if (byClass != null) {
                entity.setCounselorAccount(byClass.getCounselorAccount());
                if (StringUtils.isBlank(entity.getCounselorName())) {
                    entity.setCounselorName(byClass.getCounselorName());
                }
            }
        }
    }

    /** 公示期内提交的异议标记为「公示期反馈」，供教务处「公示与备案」集中处理 */
    private void attachPublicityFeedback(ObjectionInfoEntity entity) {
        PublicityPeriodEntity active = findActivePublicityPeriod();
        if (entity.getPublicityPeriodId() != null) {
            entity.setFeedbackSource("公示期反馈");
            return;
        }
        if (active != null) {
            entity.setPublicityPeriodId(active.getId());
            entity.setFeedbackSource("公示期反馈");
            if (StringUtils.isBlank(entity.getTitle())) {
                entity.setTitle("【公示反馈】" + active.getTitle());
            }
        } else if (StringUtils.isBlank(entity.getFeedbackSource())) {
            entity.setFeedbackSource("日常异议");
        }
    }

    private PublicityPeriodEntity findActivePublicityPeriod() {
        Date now = new Date();
        return publicityPeriodService.getOne(
                new QueryWrapper<PublicityPeriodEntity>()
                        .eq("status", "公示中")
                        .le("start_time", now)
                        .ge("end_time", now)
                        .orderByDesc("id")
                        .last("limit 1"));
    }

    private void notifyAfterObjectionSave(ObjectionInfoEntity entity) {
        if (!"公示期反馈".equals(entity.getFeedbackSource())) {
            return;
        }
        String studentLabel = StringUtils.defaultString(entity.getStudentName(), entity.getStudentNo());
        String title = "公示期新反馈";
        String content = String.format("学生 %s 在公示期内提交了反馈意见【%s】，请在「公示与备案」中查看处理。",
                studentLabel, StringUtils.defaultString(entity.getTitle(), "未命名"));
        try {
            messageProducer.sendSystemNotice("academic_affairs", title, content);
        } catch (Exception ignored) {
        }
        if (StringUtils.isNotBlank(entity.getCounselorAccount())) {
            try {
                messageProducer.sendSystemNoticeToUser("counselor", entity.getCounselorAccount(), title, content);
            } catch (Exception ignored) {
            }
        }
    }

    /** 将历史值「待审核」等统一规范为枚举标签（未审批/初审/终审/结束） */
    private void normalizeObjectionAuditStatus(ObjectionInfoEntity entity) {
        if (entity == null) return;
        AuditStatus status = AuditStatus.fromString(entity.getAuditStatus());
        if (status != null) {
            entity.setAuditStatus(status.getValue());
        }
    }

    private void normalizeObjectionAuditStatus(PageUtils page) {
        if (page == null || page.getList() == null) return;
        for (Object item : page.getList()) {
            if (item instanceof ObjectionInfoEntity) {
                normalizeObjectionAuditStatus((ObjectionInfoEntity) item);
            }
        }
    }

    private void fillCounselorName(ObjectionInfoEntity yiyixinxi) {
        String account = yiyixinxi.getCounselorAccount();
        if (account != null && !account.isEmpty()) {
            CounselorEntity counselor = counselorService.getOne(
                    new QueryWrapper<CounselorEntity>().eq("counselor_account", account));
            if (counselor != null) {
                yiyixinxi.setCounselorName(counselor.getCounselorName());
            }
        }
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ObjectionInfoEntity yiyixinxi,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            yiyixinxi.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        if (tableName.equals("counselor")) {
            yiyixinxi.setCounselorAccount((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<ObjectionInfoEntity> ew = new QueryWrapper<>();
        PageUtils page = yiyixinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yiyixinxi), params), params));
        normalizeObjectionAuditStatus(page);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ObjectionInfoEntity yiyixinxi,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date shensushijianstart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date shensushijianend,
            HttpServletRequest request) {
        QueryWrapper<ObjectionInfoEntity> ew = new QueryWrapper<>();
        if (shensushijianstart != null) ew.ge("appealTime", shensushijianstart);
        if (shensushijianend != null) ew.le("appealTime", shensushijianend);

        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";
        if ("student".equals(tableName)) {
            String username = (String) request.getSession().getAttribute("username");
            if (username != null) {
                yiyixinxi.setStudentNo(username);
            }
        }

        PageUtils page = yiyixinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yiyixinxi), params), params));
        normalizeObjectionAuditStatus(page);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ObjectionInfoEntity yiyixinxi) {
        QueryWrapper<ObjectionInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yiyixinxi, "objection_info"));
        return R.ok().put("data", yiyixinxiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ObjectionInfoEntity yiyixinxi) {
        QueryWrapper<ObjectionInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yiyixinxi, "objection_info"));
        ObjectionInfoView view = yiyixinxiService.selectView(ew);
        if (view != null) {
            normalizeObjectionAuditStatus(view);
        }
        return R.ok("查询异议信息成功").put("data", view);
    }

    @Override
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        ObjectionInfoEntity entity = yiyixinxiService.getById(id);
        normalizeObjectionAuditStatus(entity);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    @Override
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        ObjectionInfoEntity entity = yiyixinxiService.getById(id);
        normalizeObjectionAuditStatus(entity);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核异议信息")
    public R shBatch(@RequestBody Long[] ids, @RequestParam(required = false) String auditStatus,
            @RequestParam String auditReply, @RequestParam(required = false) String reviewResult,
            HttpServletRequest request) {
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";

        boolean isReject = "未通过".equals(reviewResult);

        List<ObjectionInfoEntity> list = new ArrayList<>();
        int reviewedCount = 0;

        for (Long id : ids) {
            ObjectionInfoEntity entity = yiyixinxiService.getById(id);
            if (entity == null) continue;

            AuditStatus current = AuditStatus.fromString(entity.getAuditStatus());
            if (current == null) {
                return R.error("异议【" + entity.getTitle() + "】状态异常，请联系管理员");
            }

            AuditStatus next = null;

            if ("counselor".equals(tableName) || "辅导员".equals(role)) {
                if (isReject) {
                    if (current != AuditStatus.未审批) {
                        return R.error("异议【" + entity.getTitle() + "】当前状态不允许此操作");
                    }
                    next = AuditStatus.结束;
                } else {
                    next = current.nextForCounselor();
                    if (next == null && current == AuditStatus.初审) {
                        return R.error("异议【" + entity.getTitle() + "】已由辅导员初审通过，请等待教务终审");
                    }
                    if (next == null) {
                        return R.error("异议【" + entity.getTitle() + "】已通过终审或已归档，无需重复审核");
                    }
                }
            } else if ("academic_affairs".equals(tableName) || "教务".equals(role)) {
                if (isReject) {
                    if (current != AuditStatus.初审) {
                        return R.error("异议【" + entity.getTitle() + "】当前状态不允许此操作");
                    }
                    next = AuditStatus.结束;
                } else {
                    next = current.nextForAcademic();
                    if (next == null && current == AuditStatus.未审批) {
                        return R.error("异议【" + entity.getTitle() + "】尚未经过辅导员初审，无法进行终审");
                    }
                    if (next == null) {
                        return R.error("异议【" + entity.getTitle() + "】已归档，无需重复审核");
                    }
                }
            } else if ("users".equals(tableName) || "管理员".equals(role)) {
                next = current.nextForAdmin();
                if (next == null) {
                    return R.error("异议【" + entity.getTitle() + "】已归档，无需重复操作");
                }
            }

            if (next == null) {
                return R.error("异议【" + entity.getTitle() + "】当前状态【" + current.getValue() + "】不允许此操作，请联系管理员");
            }

            entity.setAuditStatus(next.getValue());
            entity.setAuditReply(auditReply);
            list.add(entity);
            reviewedCount++;
        }

        if (list.isEmpty()) {
            return R.error("未找到可审核的异议");
        }

        yiyixinxiService.updateBatchById(list);
        return R.ok("审核完成，共处理" + reviewedCount + "条异议");
    }
}

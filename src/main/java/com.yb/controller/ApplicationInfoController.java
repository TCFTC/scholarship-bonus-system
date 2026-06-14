package com.yb.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import java.lang.*;
import java.math.*;

import com.yb.entity.ApplicationMessage;
import com.yb.enums.AuditStatus;
import com.yb.utils.*;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;

import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.BusinessInfoEntity;
import com.yb.entity.view.ApplicationInfoView;
import com.yb.service.BusinessInfoService;

import com.yb.entity.AuditLogEntity;
import com.yb.entity.BonusDistributionEntity;
import com.yb.entity.CounselorEntity;
import com.yb.entity.StudentEntity;
import com.yb.entity.SystemnoticeEntity;
import com.yb.service.ApplicationInfoService;
import com.yb.service.AuditLogService;
import com.yb.service.BonusDistributionService;
import com.yb.service.CounselorService;
import com.yb.service.StudentService;
import com.yb.service.SystemnoticeService;
import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.MPUtil;
import com.yb.utils.MapUtils;
import com.yb.utils.CommonUtil;
import com.yb.utils.EmailUtil;
import java.io.IOException;

/**
 * 申请信息
 * 后端接口
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@RestController
@RequestMapping("/applicationInfo")
public class ApplicationInfoController {
    @Autowired
    private ApplicationInfoService shenqingxinxiService;
    @Autowired
    private ApplicationMessageProducer messageProducer;
    @Autowired
    private BonusDistributionService bonusDistributionService;
    @Autowired
    private AuditLogService auditLogService;
    @Autowired
    private CounselorService counselorService;
    @Autowired
    private EmailUtil emailUtil;
    @Autowired
    private StudentService studentService;
    @Autowired
    private BusinessInfoService businessInfoService;

    private static final Set<String> ZERO_AMOUNT_CATEGORIES = Set.of("优秀干部", "其他");

    /** 优秀干部、其他及无金额项目：金额固定为 0 */
    private void normalizeApplicationAmount(ApplicationInfoEntity app) {
        if (app == null) {
            return;
        }
        if (StringUtils.isNotBlank(app.getApplicationCategory())
                && ZERO_AMOUNT_CATEGORIES.contains(app.getApplicationCategory())) {
            app.setTotalAmount(0.0);
            return;
        }
        if (StringUtils.isNotBlank(app.getBusinessName())) {
            BusinessInfoEntity biz = businessInfoService.getOne(new QueryWrapper<BusinessInfoEntity>()
                    .eq("business_name", app.getBusinessName()).last("LIMIT 1"));
            if (biz != null) {
                if (StringUtils.isBlank(app.getApplicationCategory()) && StringUtils.isNotBlank(biz.getProjectCategory())) {
                    app.setApplicationCategory(biz.getProjectCategory());
                }
                if (biz.getAmount() == null || biz.getAmount() <= 0
                        || (StringUtils.isNotBlank(biz.getProjectCategory())
                        && ZERO_AMOUNT_CATEGORIES.contains(biz.getProjectCategory()))) {
                    app.setTotalAmount(0.0);
                } else if (app.getTotalAmount() == null || app.getTotalAmount() <= 0) {
                    app.setTotalAmount(biz.getAmount());
                }
            }
        }
    }
    @Autowired
    private SystemnoticeService systemnoticeService;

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

    /** 按班级/邮箱解析负责该申请的辅导员账号 */
    private String resolveCounselorAccount(ApplicationInfoEntity app) {
        if (StringUtils.isNotBlank(app.getCounselorEmail())) {
            CounselorEntity byEmail = counselorService.getOne(
                    new QueryWrapper<CounselorEntity>().eq("email", app.getCounselorEmail()).last("LIMIT 1"));
            if (byEmail != null) {
                return byEmail.getCounselorAccount();
            }
        }
        String className = app.getClassName();
        if (StringUtils.isBlank(className) && StringUtils.isNotBlank(app.getStudentNo())) {
            StudentEntity student = studentService.getOne(
                    new QueryWrapper<StudentEntity>().eq("student_no", app.getStudentNo()).last("LIMIT 1"));
            if (student != null) {
                className = student.getClassName();
            }
        }
        if (StringUtils.isNotBlank(className)) {
            CounselorEntity byClass = counselorService.getOne(
                    new QueryWrapper<CounselorEntity>().eq("class_name", className).last("LIMIT 1"));
            if (byClass != null) {
                return byClass.getCounselorAccount();
            }
        }
        return null;
    }

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,ApplicationInfoEntity shenqingxinxi,
		HttpServletRequest request){
		String tableName = SessionUtil.getTableName(request);
		if("student".equals(tableName)) {
			shenqingxinxi.setStudentNo(SessionUtil.getUsername(request));
		}
        //设置查询条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();


        //查询结果
		PageUtils page = shenqingxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shenqingxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }


    /**
     * 前台列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,ApplicationInfoEntity shenqingxinxi,
                @RequestParam(required = false) Double alljinestart,
                @RequestParam(required = false) Double alljineend,
                @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss") Date shenqingshijianstart,
                @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss") Date shenqingshijianend,
		HttpServletRequest request){
        //设置查询条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        if(alljinestart!=null) ew.ge("totalAmount", alljinestart);
        if(alljineend!=null) ew.le("totalAmount", alljineend);
        if(shenqingshijianstart!=null) ew.ge("applicationTime", shenqingshijianstart);
        if(shenqingshijianend!=null) ew.le("applicationTime", shenqingshijianend);

        // 学生登录时，只显示同班级的申请信息
        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";
        if (tableName.equals("student")) {
            String username = (String) request.getSession().getAttribute("username");
            if (username != null) {
                StudentEntity student = studentService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", username));
                if (student != null && student.getClassName() != null) {
                    ew.eq("class_name", student.getClassName());
                }
            }
        }

        //查询结果
		PageUtils page = shenqingxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shenqingxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }




	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( ApplicationInfoEntity shenqingxinxi){
       	QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
      	ew.allEq(MPUtil.allEQMapPre( shenqingxinxi, "application_info"));
        return R.ok().put("data", shenqingxinxiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(ApplicationInfoEntity shenqingxinxi){
        QueryWrapper< ApplicationInfoEntity> ew = new QueryWrapper< ApplicationInfoEntity>();
 		ew.allEq(MPUtil.allEQMapPre( shenqingxinxi, "application_info"));
		ApplicationInfoView shenqingxinxiView =  shenqingxinxiService.selectView(ew);
		return R.ok("查询申请信息成功").put("data", shenqingxinxiView);
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        ApplicationInfoEntity shenqingxinxi = shenqingxinxiService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(shenqingxinxi,deSens);
        return R.ok().put("data", shenqingxinxi);
    }

    /**
     * 前台详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        ApplicationInfoEntity shenqingxinxi = shenqingxinxiService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(shenqingxinxi,deSens);
        return R.ok().put("data", shenqingxinxi);
    }




    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("新增申请信息")
    public R save(@RequestBody ApplicationInfoEntity shenqingxinxi, HttpServletRequest request){
        normalizeApplicationAmount(shenqingxinxi);
        shenqingxinxiService.save(shenqingxinxi);
        return R.ok().put("data",shenqingxinxi.getId());
    }
    /**
     * 前台保存
     */
    @SysLog("新增申请信息")
    @RequestMapping("/add")
    public R add(@RequestBody ApplicationInfoEntity shenqingxinxi, HttpServletRequest request){
        if(shenqingxinxi.getAuditStatus() == null || shenqingxinxi.getAuditStatus().isEmpty()) {
            shenqingxinxi.setAuditStatus(AuditStatus.未审批.getValue());
        }
        normalizeApplicationAmount(shenqingxinxi);
        shenqingxinxiService.save(shenqingxinxi);

        // 发送消息给辅导员(通过RabbitMQ)
        ApplicationMessage message = new ApplicationMessage(
                shenqingxinxi.getId(),
                shenqingxinxi.getStudentName(),
                shenqingxinxi.getStudentNo(),
                shenqingxinxi.getYewumingcheng(),
                shenqingxinxi.getAlljine(),
                "学生提交了新的奖助学金申请，请及时审核",
                "STUDENT_TO_COUNSELOR"
        );
        message.setCounselorEmail(shenqingxinxi.getCounselorEmail());
        message.setStudentEmail(shenqingxinxi.getStudentEmail());
        messageProducer.sendToCounselor(message);

        // 系统通知：发给对应班级辅导员
        String counselorAccount = resolveCounselorAccount(shenqingxinxi);
        addSystemNotice("counselor", counselorAccount,
            "新的申请通知",
            "学生 " + shenqingxinxi.getStudentName() + "（学号：" + shenqingxinxi.getStudentNo() + "）提交了【"
            + shenqingxinxi.getYewumingcheng() + "】申请，金额 "
            + (shenqingxinxi.getAlljine() != null ? shenqingxinxi.getAlljine() + "元" : "") + "，请及时审核。");

        // 创建学生系统公告通知（申请提交确认）
        addSystemNotice("student", shenqingxinxi.getStudentNo(),
            "申请已提交",
            "您的【" + shenqingxinxi.getYewumingcheng() + "】申请已成功提交，金额"
            + (shenqingxinxi.getAlljine() != null ? shenqingxinxi.getAlljine() + "元" : "")
            + "，请等待辅导员审核。");

        // 发送邮件通知
        try {
            String subject = "【奖助学金管理系统】新的申请通知";
            String content = "<html><body>" +
                    "<h3>奖助学金管理系统 - 新申请通知</h3>" +
                    "<p>您好，有学生提交了新的奖助学金申请：</p>" +
                    "<table border='1' cellpadding='5'>" +
                    "<tr><td><b>学生姓名</b></td><td>" + shenqingxinxi.getStudentName() + "</td></tr>" +
                    "<tr><td><b>学号</b></td><td>" + shenqingxinxi.getStudentNo() + "</td></tr>" +
                    "<tr><td><b>申请项目</b></td><td>" + shenqingxinxi.getYewumingcheng() + "</td></tr>" +
                    "<tr><td><b>申请金额</b></td><td>" + shenqingxinxi.getAlljine() + " 元</td></tr>" +
                    "</table><p>请及时登录系统进行审核处理。</p>" +
                    "</body></html>";

            // 优先使用表单填写的辅导员邮箱
            String counselorEmail = shenqingxinxi.getCounselorEmail();
            if (counselorEmail != null && !counselorEmail.isEmpty()) {
                emailUtil.sendHtmlEmail(counselorEmail, subject, content);
            } else {
                // 回退：发给所有辅导员(去重)
                java.util.List<CounselorEntity> counselors = counselorService.list();
                if (counselors != null) {
                    java.util.Set<String> sent = new java.util.HashSet<>();
                    for (CounselorEntity c : counselors) {
                        String email = c.getEmail();
                        if (email != null && !email.isEmpty() && sent.add(email)) {
                            emailUtil.sendHtmlEmail(email, subject, content);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return R.ok().put("data",shenqingxinxi.getId());
    }
    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改申请信息")
    public R update(@RequestBody ApplicationInfoEntity shenqingxinxi, HttpServletRequest request){
        normalizeApplicationAmount(shenqingxinxi);
        shenqingxinxiService.updateById(shenqingxinxi);
        return R.ok();
    }

    /**
     * 审核
     * 状态流转:
     *   辅导员通过: 未审批 → 初审(通知教务)
     *   辅导员未通过: 未审批 → 结束(流程终止)
     *   教务通过: 初审 → 终审(创建奖金发放记录)
     *   教务未通过: 初审 → 结束(流程终止，不发奖金)
     *   教务归档: 终审 → 结束
     */
    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核申请信息")
    public R shBatch(@RequestBody Long[] ids, @RequestParam(required = false) String auditStatus,
            @RequestParam String auditReply, @RequestParam(required = false) String reviewResult,
            HttpServletRequest request){
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";

        // reviewResult为空时兼容旧逻辑："通过"表示通过，"未通过"表示不通过
        boolean isReject = "未通过".equals(reviewResult);

        List<ApplicationInfoEntity> list = new ArrayList<ApplicationInfoEntity>();
        int reviewedCount = 0;

        for(Long id : ids) {
            ApplicationInfoEntity app = shenqingxinxiService.getById(id);
            if(app == null) continue;

            AuditStatus current = AuditStatus.fromString(app.getAuditStatus());
            if (current == null) {
                return R.error("申请【" + app.getYewumingcheng() + "】状态异常，请联系管理员");
            }

            AuditStatus next = null;
            String roleLabel = "";

            if ("counselor".equals(tableName) || "辅导员".equals(role)) {
                roleLabel = "辅导员";
                if (isReject) {
                    // 辅导员未通过 → 直接结束
                    if (current != AuditStatus.未审批) {
                        return R.error("申请【" + app.getYewumingcheng() + "】当前状态不允许此操作");
                    }
                    next = AuditStatus.结束;
                } else {
                    next = current.nextForCounselor();
                    if (next == null && current == AuditStatus.初审) {
                        return R.error("申请【" + app.getYewumingcheng() + "】已由辅导员初审通过，请等待教务终审");
                    }
                    if (next == null) {
                        return R.error("申请【" + app.getYewumingcheng() + "】已通过终审或已归档，无需重复审核");
                    }
                }
            } else if ("academic_affairs".equals(tableName) || "教务".equals(role)) {
                roleLabel = "教务";
                if (isReject) {
                    // 教务未通过 → 直接结束，不发放奖学金
                    if (current != AuditStatus.初审) {
                        return R.error("申请【" + app.getYewumingcheng() + "】当前状态不允许此操作");
                    }
                    next = AuditStatus.结束;
                } else {
                    next = current.nextForAcademic();
                    if (next == null && current == AuditStatus.未审批) {
                        return R.error("申请【" + app.getYewumingcheng() + "】尚未经过辅导员初审，无法进行终审");
                    }
                    if (next == null) {
                        return R.error("申请【" + app.getYewumingcheng() + "】已归档，无需重复审核");
                    }
                }
            } else if ("users".equals(tableName) || "管理员".equals(role)) {
                roleLabel = "管理员";
                next = current.nextForAdmin();
                if (next == null) {
                    return R.error("申请【" + app.getYewumingcheng() + "】已归档，无需重复操作");
                }
            }

            if (next == null) {
                return R.error("申请【" + app.getYewumingcheng() + "】当前状态【" + current.getValue() + "】不允许此操作，请联系管理员");
            }

            app.setAuditStatus(next.getValue());
            app.setAuditReply(auditReply);

            // 插入审核日志
            AuditLogEntity log = new AuditLogEntity();
            log.setTableName("application_info");
            log.setRecordId(app.getId());
            log.setFromStatus(current.getValue());
            log.setToStatus(next.getValue());
            log.setAuditorRole(role);
            log.setAuditorAccount(request.getSession().getAttribute("username") != null
                    ? request.getSession().getAttribute("username").toString() : "");
            log.setAuditReply(auditReply);
            log.setAuditTime(new Date());
            log.setApplicationName(app.getYewumingcheng());
            auditLogService.save(log);

            list.add(app);
            reviewedCount++;

            // 辅导员审核完成 → 通知学生；通过时额外通知教务
            if ("counselor".equals(tableName) || "辅导员".equals(role)) {
                ApplicationMessage studentMail = new ApplicationMessage();
                studentMail.setApplicationId(app.getId());
                studentMail.setStudentName(app.getStudentName());
                studentMail.setStudentNumber(app.getStudentNo());
                studentMail.setApplicationName(app.getYewumingcheng());
                studentMail.setAmount(app.getAlljine());
                studentMail.setMessage(auditReply);
                studentMail.setResult(isReject ? "未通过" : "通过");
                studentMail.setMessageType("COUNSELOR_REVIEW_TO_STUDENT");
                messageProducer.sendCounselorReviewToStudent(studentMail);

                String reviewResultLabel = isReject ? "未通过" : "通过";
                addSystemNotice("student", app.getStudentNo(),
                    "辅导员审核结果",
                    "您的【" + app.getYewumingcheng() + "】申请辅导员审核" + reviewResultLabel
                    + "，审核意见：" + (auditReply != null ? auditReply : "无") + "。");

                if (!isReject && next == AuditStatus.初审) {
                    ApplicationMessage message = new ApplicationMessage(
                            app.getId(), app.getStudentName(), app.getStudentNo(),
                            app.getYewumingcheng(), app.getAlljine(),
                            "辅导员已初审通过【" + app.getYewumingcheng() + "】，请教务处进行终审",
                            "COUNSELOR_TO_ACADEMIC");
                    messageProducer.sendToAcademic(message);

                    addSystemNotice("academic_affairs", null,
                        "待终审申请",
                        "辅导员已初审通过学生 " + app.getStudentName() + "（学号：" + app.getStudentNo() + "）的【"
                        + app.getYewumingcheng() + "】申请，金额 "
                        + (app.getAlljine() != null ? app.getAlljine() + "元" : "") + "，请进行终审。");
                }
            }

            // 教务终审通过 → 创建奖金发放记录 + 通知学生 + 通知辅导员
            if(next == AuditStatus.终审) {
                // 1. 自动创建奖金发放记录
                BonusDistributionEntity bonus = new BonusDistributionEntity();
                bonus.setApplicationId(app.getId());
                bonus.setStudentNo(app.getStudentNo());
                bonus.setStudentName(app.getStudentName());
                bonus.setBonusName(app.getYewumingcheng());
                bonus.setBonusAmount(app.getAlljine());
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, 15);
                bonus.setDistributeDate(cal.getTime());
                bonus.setStatus("待发放");
                bonusDistributionService.save(bonus);

                // 2. 通知学生已获得奖金资格
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
                String distributeDateStr = sdf.format(cal.getTime());
                String studentMsg = "恭喜！你已获得【" + app.getYewumingcheng() + "】资格，奖金"
                        + (app.getAlljine() != null ? app.getAlljine() + "元" : "")
                        + "，预计于" + distributeDateStr + "发放";
                messageProducer.sendSystemNoticeToUser("student", app.getStudentNo(), "BONUS_GRANTED", studentMsg);

                // 2.4 系统公告提醒学生填写银行卡信息
                String bankInfoNotice = "您的【" + app.getYewumingcheng() + "】申请已通过终审！请在「奖金发放」页面补充银行卡号、开户银行、持卡人姓名等信息，以便奖金及时发放。";
                messageProducer.sendSystemNoticeToUser("student", app.getStudentNo(), "BANK_INFO", bankInfoNotice);

                // 创建学生系统公告通知（奖学金获得通知）
                addSystemNotice("student", app.getStudentNo(),
                    "奖学金获得通知",
                    studentMsg);
                // 创建学生系统公告通知（银行卡填写提醒）
                addSystemNotice("student", app.getStudentNo(),
                    "填写银行卡信息",
                    bankInfoNotice);

                // 2.5 通过RabbitMQ发送邮件通知学生
                ApplicationMessage studentEmailMsg = new ApplicationMessage(
                        app.getId(), app.getStudentName(), app.getStudentNo(),
                        app.getYewumingcheng(), app.getAlljine(),
                        "恭喜！你已获得【" + app.getYewumingcheng() + "】资格，奖金"
                                + (app.getAlljine() != null ? app.getAlljine() + "元" : "")
                                + "，预计于" + distributeDateStr + "发放",
                        "FINAL_AUDIT_TO_STUDENT");
                messageProducer.sendToStudent(studentEmailMsg);

                // 3. 通知辅导员终审完成
                ApplicationMessage message = new ApplicationMessage(
                        app.getId(), app.getStudentName(), app.getStudentNo(),
                        app.getYewumingcheng(), app.getAlljine(),
                        "教务处已终审通过【" + app.getYewumingcheng() + "】，可进行归档",
                        "ACADEMIC_TO_COUNSELOR");
                messageProducer.sendToCounselor(message);
            }

            // 教务未通过 → 发送邮件通知学生
            if(next == AuditStatus.结束 && ("academic_affairs".equals(tableName) || "教务".equals(role)) && isReject) {
                ApplicationMessage studentMail = new ApplicationMessage();
                studentMail.setApplicationId(app.getId());
                studentMail.setStudentName(app.getStudentName());
                studentMail.setStudentNumber(app.getStudentNo());
                studentMail.setApplicationName(app.getYewumingcheng());
                studentMail.setAmount(app.getAlljine());
                studentMail.setMessage(auditReply);
                studentMail.setResult("未通过");
                studentMail.setMessageType("ACADEMIC_REVIEW_TO_STUDENT");
                messageProducer.sendAcademicReviewToStudent(studentMail);

                // 创建学生系统公告通知(教务审核结果)
                addSystemNotice("student", app.getStudentNo(),
                    "教务终审结果",
                    "您的【" + app.getYewumingcheng() + "】申请教务终审未通过"
                    + "，审核意见：" + (auditReply != null ? auditReply : "无") + "。");
            }

            // 归档（非驳回）→ 通知辅导员
            if(next == AuditStatus.结束 && !isReject) {
                ApplicationMessage message = new ApplicationMessage(
                        app.getId(), app.getStudentName(), app.getStudentNo(),
                        app.getYewumingcheng(), app.getAlljine(),
                        "申请【" + app.getYewumingcheng() + "】审批流程已结束，已归档",
                        "ARCHIVE_NOTIFY");
                messageProducer.sendToCounselor(message);
            }
        }

        if(list.isEmpty()) {
            return R.error("未找到可审核的申请");
        }

        shenqingxinxiService.updateBatchById(list);
        return R.ok("审核完成，共处理" + reviewedCount + "条申请");
    }
    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除申请信息")
    public R delete(@RequestBody Long[] ids){
        shenqingxinxiService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }
    /**
     * （按值统计）
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public R value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue, @RequestParam(required = false, defaultValue = "总和") String func, HttpServletRequest request) throws IOException {
        //读取文件，如果文件存在，则优先返回文件内容
        java.nio.file.Path path = java.nio.file.Paths.get("value_shenqingxinxi_" + xColumnName + "_" + yColumnName + "_timeType.json");
        if(java.nio.file.Files.exists(path)) {
            String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            return R.ok().put("data", (new org.json.JSONArray(content)).toList());
        }
        //构建查询统计条件
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("method", func);
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        String order = request.getParameter("order");
        if (StringUtils.isNotBlank(order)) {
            String orderType = request.getParameter("orderType");
            if (null != orderType) {
                if (order.equals("asc")) {
                    ew.orderByAsc(orderType.equals("x") ? xColumnName : yColumnName);
                } else {
                    ew.orderByDesc(orderType.equals("x") ? xColumnName :yColumnName);
                }
            }
        }
        if(StringUtils.isNotBlank(conditionColumn)&&StringUtils.isNotBlank(conditionValue))
        {
            String[] conditionColumns = conditionColumn.split(";");
            String[] conditionValues = conditionValue.split(";");

            for (int i = 0; i < conditionColumns.length; i++) {
                String column = conditionColumns[i];
                String value = conditionValues[i];

                // 处理范围查询：如果列名包含逗号，表示是范围查询
                if (column.contains(",")) {
                    String[] rangeColumns = column.split(",");
                    String[] rangeValues = value.split(",");

                    if (rangeColumns.length == 2 && rangeValues.length == 2) {
                        // 第一个列名使用 >= 条件
                        ew.ge(rangeColumns[0], rangeValues[0]);
                        // 第二个列名使用 <= 条件
                        ew.le(rangeColumns[1], rangeValues[1]);
                    }
                } else {
                    // 普通等值查询
                    ew.eq(column, value);
                }
            }
        }
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            ew.eq("student_no", (String)request.getSession().getAttribute("username"));
        }

        //获取结果
        List<Map<String, Object>> result = shenqingxinxiService.selectValue(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    /**
     * （按值统计(多)）
     */
    @RequestMapping("/valueMul/{xColumnName}")
    public R valueMul(@PathVariable("xColumnName") String xColumnName,@RequestParam String yColumnNameMul, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue, HttpServletRequest request)  throws IOException {
        //读取文件，如果文件存在，则优先返回文件内容
        java.nio.file.Path path = java.nio.file.Paths.get("value_shenqingxinxi_" + xColumnName + "_" + String.join("_", yColumnNameMul.split(",")) + "_timeType.json");
        if(java.nio.file.Files.exists(path)) {
            String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            return R.ok().put("data", (new org.json.JSONArray(content)).toList());
        }
        String[] yColumnNames = yColumnNameMul.split(",");
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        //构建查询统计条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        String order = request.getParameter("order");
        if (StringUtils.isNotBlank(order)) {
            String orderType = request.getParameter("orderType");
            if (null != orderType) {
                if (order.equals("asc")) {
                    ew.orderByAsc(orderType.equals("x") ? Arrays.asList(xColumnName) : Arrays.asList(yColumnNames));
                } else {
                    ew.orderByDesc(orderType.equals("x") ? Arrays.asList(xColumnName) : Arrays.asList(yColumnNames));
                }
            }
        }
        if(StringUtils.isNotBlank(conditionColumn)&&StringUtils.isNotBlank(conditionValue))
        {
            String[] conditionColumns = conditionColumn.split(";");
            String[] conditionValues = conditionValue.split(";");

            for (int i = 0; i < conditionColumns.length; i++) {
                String column = conditionColumns[i];
                String value = conditionValues[i];

                // 处理范围查询：如果列名包含逗号，表示是范围查询
                if (column.contains(",")) {
                    String[] rangeColumns = column.split(",");
                    String[] rangeValues = value.split(",");

                    if (rangeColumns.length == 2 && rangeValues.length == 2) {
                        // 第一个列名使用 >= 条件
                        ew.ge(rangeColumns[0], rangeValues[0]);
                        // 第二个列名使用 <= 条件
                        ew.le(rangeColumns[1], rangeValues[1]);
                    }
                } else {
                    // 普通等值查询
                    ew.eq(column, value);
                }
            }
        }
        List<List<Map<String, Object>>> result2 = new ArrayList<List<Map<String,Object>>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            ew.eq("student_no", (String)request.getSession().getAttribute("username"));
        }
        for(int i=0;i<yColumnNames.length;i++) {
            params.put("yColumn", yColumnNames[i]);
            List<Map<String, Object>> result = shenqingxinxiService.selectValue(params, ew);
            for(Map<String, Object> m : result) {
                for(String k : m.keySet()) {
                    if(m.get(k) instanceof Date) {
                        m.put(k, sdf.format((Date)m.get(k)));
                    }
                }
            }
            result2.add(result);
        }
        return R.ok().put("data", result2);
    }

    /**
     * （按值统计）时间统计类型
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public R valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue, @RequestParam(required = false, defaultValue = "总和") String func, HttpServletRequest request) throws IOException {
        //读取文件，如果文件存在，则优先返回文件内容
        java.nio.file.Path path = java.nio.file.Paths.get("value_shenqingxinxi_" + xColumnName + "_" + yColumnName + "_"+timeStatType+".json");
        if(java.nio.file.Files.exists(path)) {
            String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            return R.ok().put("data", (new org.json.JSONArray(content)).toList());
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        params.put("method", func);
        //构建查询统计条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        String order = request.getParameter("order");
        if (StringUtils.isNotBlank(order)) {
            String orderType = request.getParameter("orderType");
            if (null != orderType) {
                if (order.equals("asc")) {
                    ew.orderByAsc(orderType.equals("x") ? xColumnName : yColumnName);
                } else {
                    ew.orderByDesc(orderType.equals("x") ? xColumnName :yColumnName);
                }
            }
        }
        if(StringUtils.isNotBlank(conditionColumn)&&StringUtils.isNotBlank(conditionValue))
        {
            String[] conditionColumns = conditionColumn.split(";");
            String[] conditionValues = conditionValue.split(";");

            for (int i = 0; i < conditionColumns.length; i++) {
                String column = conditionColumns[i];
                String value = conditionValues[i];

                // 处理范围查询：如果列名包含逗号，表示是范围查询
                if (column.contains(",")) {
                    String[] rangeColumns = column.split(",");
                    String[] rangeValues = value.split(",");

                    if (rangeColumns.length == 2 && rangeValues.length == 2) {
                        // 第一个列名使用 >= 条件
                        ew.ge(rangeColumns[0], rangeValues[0]);
                        // 第二个列名使用 <= 条件
                        ew.le(rangeColumns[1], rangeValues[1]);
                    }
                } else {
                    // 普通等值查询
                    ew.eq(column, value);
                }
            }
        }
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            ew.eq("student_no", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = shenqingxinxiService.selectTimeStatValue(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    /**
     * （按值统计）时间统计类型(多)
     */
    @RequestMapping("/valueMul/{xColumnName}/{timeStatType}")
    public R valueMulDay(@PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType, @RequestParam String yColumnNameMul, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue, HttpServletRequest request) throws IOException
    {
        //读取文件，如果文件存在，则优先返回文件内容
        java.nio.file.Path path = java.nio.file.Paths.get("value_shenqingxinxi_" + xColumnName + "_" + String.join("_", yColumnNameMul.split(",")) + ".json");
        if (java.nio.file.Files.exists(path)) {
            String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            return R.ok().put("data", (new org.json.JSONArray(content)).toList());
        }
        String[] yColumnNames = yColumnNameMul.split(",");
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("timeStatType", timeStatType);
        //构建查询统计条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        String order = request.getParameter("order");
        if (StringUtils.isNotBlank(order)) {
            String orderType = request.getParameter("orderType");
            if (null != orderType) {
                if (order.equals("asc")) {
                    ew.orderByAsc(orderType.equals("x") ? Arrays.asList(xColumnName) : Arrays.asList(yColumnNames));
                } else {
                    ew.orderByDesc(orderType.equals("x") ? Arrays.asList(xColumnName) : Arrays.asList(yColumnNames));
                }
            }
        }
        if(StringUtils.isNotBlank(conditionColumn)&&StringUtils.isNotBlank(conditionValue))
        {
            String[] conditionColumns = conditionColumn.split(";");
            String[] conditionValues = conditionValue.split(";");

            for (int i = 0; i < conditionColumns.length; i++) {
                String column = conditionColumns[i];
                String value = conditionValues[i];

                // 处理范围查询：如果列名包含逗号，表示是范围查询
                if (column.contains(",")) {
                    String[] rangeColumns = column.split(",");
                    String[] rangeValues = value.split(",");

                    if (rangeColumns.length == 2 && rangeValues.length == 2) {
                        // 第一个列名使用 >= 条件
                        ew.ge(rangeColumns[0], rangeValues[0]);
                        // 第二个列名使用 <= 条件
                        ew.le(rangeColumns[1], rangeValues[1]);
                    }
                } else {
                    // 普通等值查询
                    ew.eq(column, value);
                }
            }
        }
        List<List<Map<String, Object>>> result2 = new ArrayList<List<Map<String,Object>>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            ew.eq("student_no", (String)request.getSession().getAttribute("username"));
        }
        for(int i=0;i<yColumnNames.length;i++) {
            params.put("yColumn", yColumnNames[i]);
            List<Map<String, Object>> result = shenqingxinxiService.selectTimeStatValue(params, ew);
            for(Map<String, Object> m : result) {
                for(String k : m.keySet()) {
                    if(m.get(k) instanceof Date) {
                        m.put(k, sdf.format((Date)m.get(k)));
                    }
                }
            }
            result2.add(result);
        }
        return R.ok().put("data", result2);
    }

    /**
     * 分组统计
     */
    @RequestMapping("/group/{columnName}")
    public R group(@PathVariable("columnName") String columnName, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue, HttpServletRequest request) throws IOException {
        //读取文件，如果文件存在，则优先返回文件内容
        java.nio.file.Path path = java.nio.file.Paths.get("group_shenqingxinxi_" + columnName + "_timeType.json");
        if(java.nio.file.Files.exists(path)){
            String content = new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
            return R.ok().put("data", (new org.json.JSONArray(content)).toList());
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("column", columnName);
        //构建查询统计条件
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        if(StringUtils.isNotBlank(conditionColumn)&&StringUtils.isNotBlank(conditionValue))
        {
            String[] conditionColumns = conditionColumn.split(";");
            String[] conditionValues = conditionValue.split(";");

            for (int i = 0; i < conditionColumns.length; i++) {
                String column = conditionColumns[i];
                String value = conditionValues[i];

                // 处理范围查询：如果列名包含逗号，表示是范围查询
                if (column.contains(",")) {
                    String[] rangeColumns = column.split(",");
                    String[] rangeValues = value.split(",");

                    if (rangeColumns.length == 2 && rangeValues.length == 2) {
                        // 第一个列名使用 >= 条件
                        ew.ge(rangeColumns[0], rangeValues[0]);
                        // 第二个列名使用 <= 条件
                        ew.le(rangeColumns[1], rangeValues[1]);
                    }
                } else {
                    // 普通等值查询
                    ew.eq(column, value);
                }
            }
        }
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            ew.eq("student_no", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = shenqingxinxiService.selectGroup(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }




    /**
     * 总数量
     */
    @RequestMapping("/count")
    public R count(@RequestParam Map<String, Object> params,ApplicationInfoEntity shenqingxinxi, @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue,  HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("student")) {
            shenqingxinxi.setStudentNo((String)request.getSession().getAttribute("username"));
        }
        QueryWrapper<ApplicationInfoEntity> ew = new QueryWrapper<ApplicationInfoEntity>();
        long count = shenqingxinxiService.count(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, shenqingxinxi), params), params));
        return R.ok().put("data", count);
    }

}
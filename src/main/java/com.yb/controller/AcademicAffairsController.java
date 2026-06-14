package com.yb.controller;

import java.util.*;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.yb.entity.ExamScoreExcelData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.AcademicAffairsEntity;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.ApplicationMessage;
import com.yb.entity.ExamScoreEntity;
import com.yb.entity.TokenEntity;
import com.yb.entity.view.AcademicAffairsView;
import com.yb.service.AcademicAffairsService;
import com.yb.service.ApplicationInfoService;
import com.yb.service.ExamScoreService;
import com.yb.service.TokenService;
import com.yb.utils.*;

@RestController
@RequestMapping("/academicAffairs")
public class AcademicAffairsController extends BaseController<AcademicAffairsEntity, AcademicAffairsService> {

    @Autowired
    private AcademicAffairsService jiaowuService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private ExamScoreService kaoshichengjiService;
    @Autowired
    private ApplicationInfoService applicationInfoService;
    @Autowired
    private ApplicationMessageProducer messageProducer;
    @Autowired
    private RelatedInfoEnricher relatedInfoEnricher;

    @Override
    protected String getTableName() {
        return "academic_affairs";
    }

    // ==================== 认证相关 ====================

    @IgnoreAuth
    @RequestMapping("/login")
    public R login(String username, String password, String captcha, HttpServletRequest request) {
        AcademicAffairsEntity u = jiaowuService.getOne(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", username));
        if (u == null || !u.getPassword().equals(password)) {
            return R.error("账号或密码不正确");
        }
        String token = tokenService.generateToken(u.getId(), username, "academic_affairs", "教务");
        return R.ok().put("token", token);
    }

    @IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody AcademicAffairsEntity jiaowu) {
        AcademicAffairsEntity u = jiaowuService.getOne(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount()));
        if (u != null) return R.error("注册用户已存在");
        if (jiaowuService.count(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount())) > 0)
            return R.error("教务账号已存在");
        jiaowu.setId(new Date().getTime());
        jiaowuService.save(jiaowu);
        return R.ok();
    }

    @RequestMapping("/logout")
    public R logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return R.ok("退出成功");
    }

    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request) {
        Long id = (Long) request.getSession().getAttribute("userId");
        AcademicAffairsEntity u = jiaowuService.getById(id);
        return R.ok().put("data", u);
    }

    @IgnoreAuth
    @RequestMapping("/resetPass")
    public R resetPass(String username, HttpServletRequest request) {
        AcademicAffairsEntity u = jiaowuService.getOne(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", username));
        if (u == null) return R.error("账号不存在");
        u.setPassword("123456");
        jiaowuService.updateById(u);
        return R.ok("密码已重置为：123456");
    }

    @RequestMapping("/accountList")
    public R getAccountList(@RequestParam Map<String, Object> params, AcademicAffairsEntity jiaowu) {
        QueryWrapper<AcademicAffairsEntity> ew = new QueryWrapper<>();
        QueryWrapper<AcademicAffairsEntity> wrapper = MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiaowu), params), params);
        List<Map> list = jiaowuService.list(wrapper).stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getId());
            map.put("account", v.getAcademicAccount());
            return map;
        }).collect(Collectors.toList());
        return R.ok().put("data", list);
    }

    // ==================== CRUD覆写 ====================

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, AcademicAffairsEntity entity,
            HttpServletRequest request) {
        QueryWrapper<AcademicAffairsEntity> ew = new QueryWrapper<>();
        PageUtils page = jiaowuService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, AcademicAffairsEntity jiaowu,
            @RequestParam(required = false) Double nianlingstart,
            @RequestParam(required = false) Double nianlingend,
            HttpServletRequest request) {
        QueryWrapper<AcademicAffairsEntity> ew = new QueryWrapper<>();
        if (nianlingstart != null) ew.ge("age", nianlingstart);
        if (nianlingend != null) ew.le("age", nianlingend);
        PageUtils page = jiaowuService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiaowu), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增教务")
    public R save(@RequestBody AcademicAffairsEntity jiaowu, HttpServletRequest request) {
        if (jiaowuService.count(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount())) > 0)
            return R.error("教务账号已存在");
        AcademicAffairsEntity u = jiaowuService.getOne(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount()));
        if (u != null) return R.error("用户已存在");
        jiaowu.setId(new Date().getTime());
        jiaowuService.save(jiaowu);
        return R.ok().put("data", jiaowu.getId());
    }

    @Override
    @RequestMapping("/add")
    @SysLog("新增教务")
    public R add(@RequestBody AcademicAffairsEntity jiaowu, HttpServletRequest request) {
        if (jiaowuService.count(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount())) > 0)
            return R.error("教务账号已存在");
        AcademicAffairsEntity u = jiaowuService.getOne(new QueryWrapper<AcademicAffairsEntity>().eq("academic_account", jiaowu.getAcademicAccount()));
        if (u != null) return R.error("用户已存在");
        jiaowu.setId(new Date().getTime());
        jiaowuService.save(jiaowu);
        return R.ok().put("data", jiaowu.getId());
    }

    @Override
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改教务")
    public R update(@RequestBody AcademicAffairsEntity jiaowu, HttpServletRequest request) {
        if (jiaowuService.count(new QueryWrapper<AcademicAffairsEntity>().ne("id", jiaowu.getId())
                .eq("academic_account", jiaowu.getAcademicAccount())) > 0)
            return R.error("教务账号已存在");
        jiaowuService.updateById(jiaowu);
        if (null != jiaowu.getAcademicAccount()) {
            TokenEntity tokenEntity = new TokenEntity();
            tokenEntity.setUsername(jiaowu.getAcademicAccount());
            tokenService.update(tokenEntity, new UpdateWrapper<TokenEntity>().eq("user_id", jiaowu.getId()));
        }
        return R.ok();
    }

    @RequestMapping("/lists")
    public R lists(AcademicAffairsEntity jiaowu) {
        QueryWrapper<AcademicAffairsEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(jiaowu, "academic_affairs"));
        return R.ok().put("data", jiaowuService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(AcademicAffairsEntity jiaowu) {
        QueryWrapper<AcademicAffairsEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(jiaowu, "academic_affairs"));
        AcademicAffairsView view = jiaowuService.selectView(ew);
        return R.ok("查询教务成功").put("data", view);
    }

    // ==================== 成绩管理（教务处核心功能） ====================

    /**
     * 成绩列表 - 教务处可查看管理所有学生成绩
     */
    @RequestMapping("/grade/page")
    public R gradePage(@RequestParam Map<String, Object> params, ExamScoreEntity kaoshichengji,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            kaoshichengji.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
        PageUtils page = kaoshichengjiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, kaoshichengji), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    /**
     * 教务处新增学生成绩
     */
    @RequestMapping("/grade/save")
    @SysLog("教务处新增成绩")
    public R saveGrade(@RequestBody ExamScoreEntity kaoshichengji, HttpServletRequest request) {
        validateAcademicAffairs(request);
        kaoshichengjiService.save(kaoshichengji);
        return R.ok("成绩录入成功").put("data", kaoshichengji.getId());
    }

    /**
     * 教务处修改学生成绩
     */
    @RequestMapping("/grade/update")
    @Transactional
    @SysLog("教务处修改成绩")
    public R updateGrade(@RequestBody ExamScoreEntity kaoshichengji, HttpServletRequest request) {
        validateAcademicAffairs(request);
        kaoshichengjiService.updateById(kaoshichengji);
        return R.ok("成绩修改成功");
    }

    /**
     * 教务处删除学生成绩
     */
    @RequestMapping("/grade/delete")
    @SysLog("教务处删除成绩")
    public R deleteGrade(@RequestBody Long[] ids, HttpServletRequest request) {
        validateAcademicAffairs(request);
        kaoshichengjiService.removeBatchByIds(Arrays.asList(ids));
        return R.ok("成绩删除成功");
    }

    /**
     * 批量导入学生成绩（Excel）
     */
    @RequestMapping("/grade/importExcel")
    @SysLog("教务处导入成绩Excel")
    public R importGradeExcel(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        validateAcademicAffairs(request);
        Long academicAffairsId = (Long) request.getSession().getAttribute("userId");

        try {
            List<String> errors = new ArrayList<>();
            int[] counters = new int[2]; // [0]=success, [1]=fail

            EasyExcel.read(file.getInputStream(), ExamScoreExcelData.class,
                    new AnalysisEventListener<ExamScoreExcelData>() {
                        @Override
                        public void invoke(ExamScoreExcelData data, AnalysisContext context) {
                            try {
                                if (StringUtils.isBlank(data.getStudentNo())) {
                                    counters[1]++;
                                    errors.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：学号为空");
                                    return;
                                }
                                ExamScoreEntity entity = new ExamScoreEntity();
                                entity.setStudentNo(data.getStudentNo());
                                entity.setStudentName(data.getStudentName());
                                entity.setDepartment(data.getDepartment());
                                entity.setClassName(data.getClassName());
                                entity.setScore(data.getScore());
                                entity.setSubject(data.getSubject());
                                entity.setRemark(data.getRemark());
                                entity.setAcademicAffairsId(academicAffairsId);

                                if (StringUtils.isNotBlank(data.getExamTime())) {
                                    try {
                                        entity.setExamTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(data.getExamTime()));
                                    } catch (Exception e) {
                                        entity.setExamTime(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(data.getExamTime()));
                                    }
                                }
                                relatedInfoEnricher.applyOnSave(entity);
                                kaoshichengjiService.save(entity);
                                counters[0]++;
                            } catch (Exception e) {
                                counters[1]++;
                                errors.add("第" + (context.readRowHolder().getRowIndex() + 1) + "行：" + e.getMessage());
                            }
                        }

                        @Override
                        public void doAfterAllAnalysed(AnalysisContext context) {}
                    }).sheet().doRead();

            Map<String, Object> result = new HashMap<>();
            result.put("successCount", counters[0]);
            result.put("failCount", counters[1]);
            result.put("errors", errors);
            return R.ok("导入完成：成功" + counters[0] + "条，失败" + counters[1] + "条").put("data", result);
        } catch (Exception e) {
            return R.error("导入失败：" + e.getMessage());
        }
    }


    /**
     * 导出学生成绩模板
     */
    @RequestMapping("/grade/exportTemplate")
    @SysLog("导出成绩模板")
    public void exportGradeTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" +
                    java.net.URLEncoder.encode("成绩导入模板.xlsx", "UTF-8"));

            ExamScoreExcelData example = new ExamScoreExcelData();
            example.setStudentNo("2023001");
            example.setStudentName("张三");
            example.setDepartment("计算机学院");
            example.setClassName("软件工程一班");
            example.setScore("85.5");
            example.setExamTime("2025-06-15 09:00:00");
            example.setSubject("高等数学");
            example.setRemark("期末考试成绩");

            EasyExcel.write(response.getOutputStream(), ExamScoreExcelData.class)
                    .sheet("成绩导入模板")
                    .doWrite(java.util.Collections.singletonList(example));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 导出学生成绩列表
     */
    @RequestMapping("/grade/exportExcel")
    @SysLog("导出成绩Excel")
    public void exportGradeExcel(@RequestParam Map<String, Object> params,
            ExamScoreEntity kaoshichengji, HttpServletResponse response) {
        try {
            QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
            ew = MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, kaoshichengji), params), params);
            List<ExamScoreEntity> list = kaoshichengjiService.list(ew);

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<ExamScoreExcelData> exportList = list.stream().map(e -> {
                ExamScoreExcelData dto = new ExamScoreExcelData();
                dto.setStudentNo(e.getStudentNo() != null ? e.getStudentNo() : "");
                dto.setStudentName(e.getStudentName() != null ? e.getStudentName() : "");
                dto.setDepartment(e.getDepartment() != null ? e.getDepartment() : "");
                dto.setClassName(e.getClassName() != null ? e.getClassName() : "");
                dto.setScore(e.getScore() != null ? e.getScore() : "");
                dto.setExamTime(e.getExamTime() != null ? sdf.format(e.getExamTime()) : "");
                dto.setSubject(e.getSubject() != null ? e.getSubject() : "");
                dto.setRemark(e.getRemark() != null ? e.getRemark() : "");
                return dto;
            }).collect(Collectors.toList());

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" +
                    java.net.URLEncoder.encode("学生成绩列表.xlsx", "UTF-8"));

            EasyExcel.write(response.getOutputStream(), ExamScoreExcelData.class)
                    .sheet("学生成绩")
                    .doWrite(exportList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ==================== 申请审核（教务终审） ====================

    /**
     * 教务终审申请
     * 将状态从"初次审批"流转到"终审"（最终通过）
     */
    @RequestMapping("/reviewApplication")
    @Transactional
    @SysLog("教务终审申请")
    public R reviewApplication(@RequestBody Long[] ids, @RequestParam String auditReply,
            HttpServletRequest request) {
        validateAcademicAffairs(request);
        List<ApplicationInfoEntity> list = new ArrayList<>();
        for (Long id : ids) {
            ApplicationInfoEntity app = applicationInfoService.getById(id);
            if (app == null) continue;
            app.setAuditStatus("终审");
            app.setAuditReply(auditReply);
            list.add(app);

            // 通知辅导员审批已完成
            ApplicationMessage message = new ApplicationMessage(
                    app.getId(),
                    app.getStudentName(),
                    app.getStudentNo(),
                    app.getYewumingcheng(),
                    app.getAlljine(),
                    "教务处已完成最终审批，该申请已结束",
                    "ACADEMIC_TO_COUNSELOR"
            );
            messageProducer.sendToCounselor(message);
        }
        applicationInfoService.updateBatchById(list);
        return R.ok("终审完成");
    }

    /**
     * 查询学生成绩（审核时调用）
     */
    @RequestMapping("/studentScore/{studentNo}")
    public R getStudentScore(@PathVariable String studentNo, HttpServletRequest request) {
        validateAcademicAffairs(request);
        List<ExamScoreEntity> scores = kaoshichengjiService.list(
                new QueryWrapper<ExamScoreEntity>().eq("student_no", studentNo));
        return R.ok().put("data", scores);
    }

    // ==================== 辅助方法 ====================

    private void validateAcademicAffairs(HttpServletRequest request) {
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        if (!"academic_affairs".equals(role) && !"教务".equals(role) && !"管理员".equals(role)) {
            throw new RuntimeException("仅教务处可操作学生成绩");
        }
    }
}

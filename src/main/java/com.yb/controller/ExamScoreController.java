package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.yb.entity.ExamScoreExcelData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ExamScoreEntity;
import com.yb.entity.view.ExamScoreView;
import com.yb.service.CounselorService;
import com.yb.service.ExamScoreService;
import com.yb.utils.*;

@RestController
@RequestMapping("/examScore")
public class ExamScoreController extends BaseController<ExamScoreEntity, ExamScoreService> {

    @Autowired
    private ExamScoreService kaoshichengjiService;
    @Autowired
    private CounselorService counselorService;
    @Autowired
    private RelatedInfoEnricher relatedInfoEnricher;

    @Override
    protected String getTableName() {
        return "exam_score";
    }

    /** 学生仅查本人学号；辅导员仅查所辖记录 */
    private void applyRoleScope(ExamScoreEntity entity, HttpServletRequest request) {
        String tableName = SessionUtil.getTableName(request);
        String username = SessionUtil.getUsername(request);
        if ("student".equals(tableName) && StringUtils.isNotBlank(username)) {
            entity.setStudentNo(username);
        } else if ("counselor".equals(tableName) && StringUtils.isNotBlank(username)) {
            entity.setCounselorAccount(username);
        }
    }

    /** 学生/辅导员详情仅可查权限范围内记录 */
    private R denyIfOutOfScope(ExamScoreEntity entity) {
        if (entity == null) {
            return R.error("记录不存在");
        }
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String sessionTable = SessionUtil.getTableName(request);
        String username = SessionUtil.getUsername(request);
        if ("student".equals(sessionTable) && StringUtils.isNotBlank(username)
                && !username.equals(entity.getStudentNo())) {
            return R.error("无权查看该成绩");
        }
        if ("counselor".equals(sessionTable) && StringUtils.isNotBlank(username)
                && StringUtils.isNotBlank(entity.getCounselorAccount())
                && !username.equals(entity.getCounselorAccount())) {
            return R.error("无权查看该成绩");
        }
        return null;
    }

    @Override
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        ExamScoreEntity entity = kaoshichengjiService.getById(id);
        R denied = denyIfOutOfScope(entity);
        if (denied != null) {
            return denied;
        }
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    @Override
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        ExamScoreEntity entity = kaoshichengjiService.getById(id);
        R denied = denyIfOutOfScope(entity);
        if (denied != null) {
            return denied;
        }
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ExamScoreEntity kaoshichengji,
            HttpServletRequest request) {
        applyRoleScope(kaoshichengji, request);
        QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
        PageUtils page = kaoshichengjiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, kaoshichengji), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ExamScoreEntity kaoshichengji,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date kaoshishijianstart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date kaoshishijianend,
            HttpServletRequest request) {
        applyRoleScope(kaoshichengji, request);
        QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
        if (kaoshishijianstart != null) ew.ge("exam_time", kaoshishijianstart);
        if (kaoshishijianend != null) ew.le("exam_time", kaoshishijianend);
        PageUtils page = kaoshichengjiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, kaoshichengji), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ExamScoreEntity kaoshichengji) {
        QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(kaoshichengji, "exam_score"));
        return R.ok().put("data", kaoshichengjiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ExamScoreEntity kaoshichengji) {
        QueryWrapper<ExamScoreEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(kaoshichengji, "exam_score"));
        ExamScoreView view = kaoshichengjiService.selectView(ew);
        return R.ok("查询考试成绩成功").put("data", view);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增考试成绩")
    public R save(@RequestBody ExamScoreEntity entity, HttpServletRequest request) {
        CounselorNameSync.applyToExamScore(counselorService, entity);
        kaoshichengjiService.save(entity);
        return R.ok();
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增考试成绩")
    public R add(@RequestBody ExamScoreEntity entity, HttpServletRequest request) {
        CounselorNameSync.applyToExamScore(counselorService, entity);
        kaoshichengjiService.save(entity);
        return R.ok();
    }

    @Override
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改考试成绩")
    public R update(@RequestBody ExamScoreEntity entity, HttpServletRequest request) {
        CounselorNameSync.applyToExamScore(counselorService, entity);
        kaoshichengjiService.updateById(entity);
        return R.ok();
    }

    /**
     * 导入Excel成绩
     */
    @RequestMapping("/importExcel")
    @SysLog("导入成绩Excel")
    public R importExcel(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        try {
            List<String> errors = new ArrayList<>();
            int[] counters = new int[2];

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

                                if (StringUtils.isNotBlank(data.getExamTime())) {
                                    try {
                                        entity.setExamTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(data.getExamTime()));
                                    } catch (Exception e) {
                                        entity.setExamTime(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(data.getExamTime()));
                                    }
                                }
                                Object sessionTable = request.getSession().getAttribute("tableName");
                                if (sessionTable != null && "counselor".equals(sessionTable.toString())) {
                                    String account = (String) request.getSession().getAttribute("username");
                                    entity.setCounselorAccount(account);
                                    CounselorNameSync.applyToExamScore(counselorService, entity);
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
     * 下载导入模板
     */
    @RequestMapping("/exportTemplate")
    public void exportTemplate(HttpServletResponse response) {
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
}

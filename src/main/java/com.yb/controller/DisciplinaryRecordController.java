package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.DisciplinaryRecordEntity;
import com.yb.entity.DisciplinaryRecordExcelData;
import com.yb.service.DisciplinaryRecordService;
import com.yb.utils.*;

@RestController
@RequestMapping("/disciplinaryRecord")
public class DisciplinaryRecordController extends BaseController<DisciplinaryRecordEntity, DisciplinaryRecordService> {

    @Autowired
    private DisciplinaryRecordService disciplinaryRecordService;
    @Autowired
    private RelatedInfoEnricher relatedInfoEnricher;

    @Override
    protected String getTableName() {
        return "disciplinary_record";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, DisciplinaryRecordEntity entity,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            entity.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<DisciplinaryRecordEntity> ew = new QueryWrapper<>();
        PageUtils page = disciplinaryRecordService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, DisciplinaryRecordEntity entity,
            HttpServletRequest request) {
        QueryWrapper<DisciplinaryRecordEntity> ew = new QueryWrapper<>();
        PageUtils page = disciplinaryRecordService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(DisciplinaryRecordEntity entity) {
        QueryWrapper<DisciplinaryRecordEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "disciplinary_record"));
        return R.ok().put("data", disciplinaryRecordService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(DisciplinaryRecordEntity entity) {
        QueryWrapper<DisciplinaryRecordEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "disciplinary_record"));
        return R.ok("查询违纪记录成功").put("data", disciplinaryRecordService.selectView(ew));
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增违纪记录")
    public R save(@RequestBody DisciplinaryRecordEntity entity, HttpServletRequest request) {
        disciplinaryRecordService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/add")
    @SysLog("新增违纪记录")
    public R add(@RequestBody DisciplinaryRecordEntity entity, HttpServletRequest request) {
        disciplinaryRecordService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/update")
    @SysLog("修改违纪记录")
    public R update(@RequestBody DisciplinaryRecordEntity entity, HttpServletRequest request) {
        disciplinaryRecordService.updateById(entity);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除违纪记录")
    public R delete(@RequestBody Long[] ids) {
        disciplinaryRecordService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }

    @RequestMapping("/importExcel")
    @SysLog("导入违纪记录Excel")
    public R importExcel(@RequestParam("file") MultipartFile file) {
        try {
            DisciplinaryRecordExcelImport.ImportResult parsed = DisciplinaryRecordExcelImport.parse(file);
            if (!parsed.errors.isEmpty() && parsed.entities.isEmpty()) {
                return R.error(String.join("；", parsed.errors));
            }

            int success = 0;
            for (DisciplinaryRecordEntity entity : parsed.entities) {
                relatedInfoEnricher.applyOnSave(entity);
                disciplinaryRecordService.save(entity);
                success++;
            }

            int fail = parsed.failCount;
            if (success == 0 && fail == 0) {
                return R.error("未读取到有效数据行。请使用「下载模板」获取表头，从第2行起填写学号等信息后再导入");
            }
            if (fail > 0) {
                return R.ok("成功导入 " + success + " 条，失败 " + fail + " 条。失败原因：" + String.join("；", parsed.errors));
            }
            return R.ok("成功导入 " + success + " 条数据");
        } catch (Exception e) {
            return R.error("导入失败：" + e.getMessage());
        }
    }

    @RequestMapping("/exportTemplate")
    public void exportTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" +
                    java.net.URLEncoder.encode("违纪记录导入模板.xlsx", "UTF-8"));

            DisciplinaryRecordExcelData example = new DisciplinaryRecordExcelData();
            example.setStudentNo("2023001");
            example.setStudentName("张三");
            example.setDepartment("计算机学院");
            example.setClassName("软件工程一班");
            example.setViolationType("旷课");
            example.setViolationDescription("累计旷课超过规定学时");
            example.setViolationDate("2025-01-15");
            example.setStatus("有效");

            EasyExcel.write(response.getOutputStream(), DisciplinaryRecordExcelData.class)
                    .sheet("违纪记录导入模板")
                    .doWrite(Collections.singletonList(example));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

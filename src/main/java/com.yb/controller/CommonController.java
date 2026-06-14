package com.yb.controller;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.hankcs.hanlp.HanLP;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.json.JSONArray;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.yb.annotation.IgnoreAuth;
import com.baidu.aip.face.AipFace;
import com.baidu.aip.face.MatchRequest;
import com.baidu.aip.util.Base64Util;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ApplicationMessage;
import com.yb.entity.ConfigEntity;
import com.yb.service.CommonService;
import com.yb.service.ConfigService;
import com.yb.utils.*;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import org.apache.commons.io.IOUtils;

/**
 * 通用接口
 */
@RestController
public class CommonController{
    @Autowired
    private CommonService commonService;

    private static AipFace client = null;

    @Autowired
    private ConfigService configService;

    @Autowired
    private ApplicationMessageProducer messageProducer;

    @IgnoreAuth
    @RequestMapping({"/", ""})
    public void index(HttpServletResponse response) throws IOException {
        response.sendRedirect("/springboot/admin/index.html");
    }

    /**
     * 把CamelCase表名/列名转为snake_case
     * 前端传schoolClass→数据库school_class, className→class_name
     */
    private String toTableName(String camelCase) {
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    // ==================== 原有通用接口 ====================

    @IgnoreAuth
    @RequestMapping("/option/{tableName}/{columnName}")
    public R getOption(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName,
            @RequestParam(required = false) String conditionColumn, @RequestParam(required = false) String conditionValue,
            String level, String parent, HttpServletRequest request) throws IOException {
        Map<String, Object> params = new HashMap<>();
        tableName = toTableName(tableName);
        columnName = toTableName(columnName);
        params.put("table", tableName);
        params.put("column", columnName);
        if(StringUtils.isNotBlank(level)) params.put("level", level);
        if(StringUtils.isNotBlank(parent)) params.put("parent", parent);
        if(StringUtils.isNotBlank(conditionColumn)) params.put("conditionColumn", toTableName(conditionColumn));
        if(StringUtils.isNotBlank(conditionValue)) params.put("conditionValue", conditionValue);
        params.putAll(CommonUtil.parseRequest(request));
        // 转换refConditionColumn为snake_case
        if(params.containsKey("refConditionColumn")) {
            params.put("refConditionColumn", toTableName(params.get("refConditionColumn").toString()));
        }
        List<String> data = commonService.getOption(params);
        return R.ok().put("data", data);
    }

    @IgnoreAuth
    @RequestMapping("/follow/{tableName}/{columnName}")
    public R getFollowByOption(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName,
            @RequestParam String columnValue) {
        Map<String, Object> params = new HashMap<>();
        tableName = toTableName(tableName);
        params.put("table", tableName);
        params.put("column", toTableName(columnName));
        params.put("columnValue", columnValue);
        Map<String, Object> result = commonService.getFollowByOption(params);
        Object o = null;
        try {
            // 把 snake_case 表名转成 CamelCase 实体类名
            String[] parts = tableName.split("_");
            StringBuilder className = new StringBuilder();
            for (String p : parts) {
                if (p.length() > 0) className.append(p.substring(0, 1).toUpperCase()).append(p.substring(1));
            }
            Class<?> c1 = Class.forName("com.yb.entity." + className + "Entity");
            o = MapUtils.mapToObject(result, c1);
        } catch (Exception e) {
            // 实体类不存在时，直接返回原始Map数据
            o = result;
        }
        return R.ok().put("data", o);
    }

    @RequestMapping("/sh/{tableName}")
    public R sh(@PathVariable("tableName") String tableName, @RequestBody Map<String, Object> map) {
        map.put("table", toTableName(tableName));
        commonService.sh(map);
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/remind/{tableName}/{columnName}/{type}")
    public R remindCount(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName,
                         @PathVariable("type") String type, @RequestParam Map<String, Object> map) {
        map.put("table", toTableName(tableName));
        map.put("column", toTableName(columnName));
        map.put("type", type);
        if(type.equals("2")) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar c = Calendar.getInstance();
            Date remindStartDate = null;
            Date remindEndDate = null;
            if(map.get("remindstart")!=null) {
                Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH,remindStart);
                remindStartDate = c.getTime();
                map.put("remindstart", sdf.format(remindStartDate));
            }
            if(map.get("remindend")!=null) {
                Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH,remindEnd);
                remindEndDate = c.getTime();
                map.put("remindend", sdf.format(remindEndDate));
            }
        }
        int count = commonService.remindCount(map);
        return R.ok().put("count", count);
    }

    @IgnoreAuth
    @RequestMapping("/cal/{tableName}/{columnName}")
    public R cal(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName) {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("column", toTableName(columnName));
        Map<String, Object> result = commonService.selectCal(params);
        return R.ok().put("data", result);
    }

    @IgnoreAuth
    @RequestMapping("/group/{tableName}/{columnName}")
    public R group(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName) {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("column", toTableName(columnName));
        List<Map<String, Object>> result = commonService.selectGroup(params);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) m.put(k, sdf.format((Date)m.get(k)));
            }
        }
        return R.ok().put("data", result);
    }

    @IgnoreAuth
    @RequestMapping("/wordCloud/{tableName}/{columnName}")
    public R wordCloud(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName) {
        if (tableName == null || tableName.isEmpty() || columnName == null || columnName.isEmpty()) {
            return R.error("Table name and column name cannot be empty");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("column", toTableName(columnName));
        List<Map<String, Object>> result = new ArrayList<>();
        List<String> listText = commonService.selectGroup(params).stream()
                .map(m -> m.get(columnName).toString()).collect(Collectors.toList());
        Map<String, Integer> keywordCounts = new HashMap<>();
        for (String text : listText) {
            List<String> phrases = HanLP.extractPhrase(text, 10);
            for (String phrase : phrases) {
                keywordCounts.put(phrase, keywordCounts.getOrDefault(phrase, 0) + 1);
            }
        }
        keywordCounts.forEach((key, value) -> {
            Map<String, Object> item = new HashMap<>();
            item.put(columnName, key);
            item.put("total", value);
            result.add(item);
        });
        return R.ok().put("data", result);
    }

    @RequestMapping("/updateColumn/{tableName}/{type}")
    public R updateColumn(@PathVariable("tableName") String tableName, @PathVariable("type") int type,
            HttpServletRequest request) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("tableName", toTableName(tableName));
        params.put("type", type);
        params.putAll(CommonUtil.parseRequest(request));
        // 保留原始camelCase用于result map查找
        String csuUpdateColumn = (String) params.get("csuUpdateColumn");
        String csuConditionColumn = (String) params.get("csuConditionColumn");
        // SQL中的列名需转为snake_case
        params.put("csuUpdateColumn", toTableName(csuUpdateColumn));
        params.put("csuConditionColumn", toTableName(csuConditionColumn));
        if (type == 1) {
            Map<String, Object> params1 = new HashMap<>();
            params1.put("table", toTableName(tableName));
            params1.put("column", toTableName(csuConditionColumn));
            params1.put("columnValue", params.get("csuConditionColumnValue"));
            Map<String, Object> res = commonService.getFollowByOption(params1);
            if (res != null && res.get(csuUpdateColumn)
                    .equals(params.get("csuUpdateColumnValue").toString())) {
                return R.error("更新失败");
            }
        }
        if (commonService.updateColumn(params)) return R.ok("更新成功");
        return R.error("库存不足");
    }

    @RequestMapping("/deleteColumn/{tableName}")
    public R deleteColumn(@PathVariable("tableName") String tableName, HttpServletRequest request) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("tableName", toTableName(tableName));
        params.putAll(CommonUtil.parseRequest(request));
        // SQL中的列名需转为snake_case
        if (params.containsKey("csuConditionColumn")) {
            params.put("csuConditionColumn", toTableName(params.get("csuConditionColumn").toString()));
        }
        if (commonService.deleteColumn(params)) return R.ok("删除成功");
        return R.error("删除失败");
    }

    @RequestMapping("/comment/list")
    public R comment(HttpServletRequest request) throws Exception {
        List result = new ArrayList<>();
        List<String> tableNames = new ArrayList<>();
        tableNames.add("review_discussion");
        for (String tableName : tableNames) {
            QueryWrapper wrapper = new QueryWrapper();
            wrapper.select("*,'" + tableName.replace("discuss","") + "' AS tableName");
            if (!request.getSession().getAttribute("role").toString().equals("管理员")) {
                wrapper.eq("user_id", request.getSession().getAttribute("userId"));
            }
            List list = (List) SpringContextUtils.getBeanMethod(tableName + "Service", "listMaps",
                    new Class[]{Wrapper.class}, new Object[]{wrapper});
            if (!list.isEmpty()) result.addAll(list);
        }
        return R.ok().put("data", result);
    }

    @IgnoreAuth
    @RequestMapping("/value/{tableName}/{xColumnName}/{yColumnName}")
    public R value(@PathVariable("tableName") String tableName, @PathVariable("yColumnName") String yColumnName,
            @PathVariable("xColumnName") String xColumnName) {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("xColumn", toTableName(xColumnName));
        params.put("yColumn", toTableName(yColumnName));
        List<Map<String, Object>> result = commonService.selectValue(params);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) m.put(k, sdf.format((Date)m.get(k)));
            }
        }
        return R.ok().put("data", result);
    }

    @IgnoreAuth
    @RequestMapping("/value/{tableName}/{xColumnName}/{yColumnName}/{timeStatType}")
    public R valueDay(@PathVariable("tableName") String tableName, @PathVariable("yColumnName") String yColumnName,
            @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType) {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("xColumn", toTableName(xColumnName));
        params.put("yColumn", toTableName(yColumnName));
        params.put("timeStatType", timeStatType);
        List<Map<String, Object>> result = commonService.selectTimeStatValue(params);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) m.put(k, sdf.format((Date)m.get(k)));
            }
        }
        return R.ok().put("data", result);
    }

    // ==================== 新增复杂功能接口 ====================

    /**
     * 通用批量审核
     */
    @RequestMapping("/shBatch/{tableName}")
    public R shBatch(@PathVariable("tableName") String tableName, @RequestBody Long[] ids,
            @RequestParam(defaultValue = "是") String auditStatus,
            @RequestParam(defaultValue = "") String auditReply,
            @RequestParam(defaultValue = "通过") String reviewResult) {
        Map<String, Object> map = new HashMap<>();
        map.put("table", toTableName(tableName));
        map.put("ids", Arrays.asList(ids));
        map.put("sfsh", auditStatus);
        map.put("shhf", auditReply);
        commonService.shBatch(map);
        // 发送审核通知
        try {
            ApplicationMessage msg = new ApplicationMessage();
            msg.setType("AUDIT_BATCH");
            msg.setContent("表[" + tableName + "]批量审核完成，状态:" + auditStatus);
            msg.setSendtime(new Date());
            messageProducer.sendToCounselor(msg);
        } catch (Exception ignored) {}
        return R.ok("批量审核完成");
    }

    /**
     * 通用批量状态更新
     */
    @RequestMapping("/batchUpdateStatus/{tableName}")
    public R batchUpdateStatus(@PathVariable("tableName") String tableName, @RequestBody Map<String, Object> map) {
        map.put("table", toTableName(tableName));
        if (map.containsKey("column")) map.put("column", toTableName(map.get("column").toString()));
        commonService.batchUpdateStatus(map);
        return R.ok("批量更新完成");
    }

    /**
     * 通用Excel导出
     */
    @IgnoreAuth
    @RequestMapping("/exportExcel/{tableName}")
    public void exportExcel(@PathVariable("tableName") String tableName,
            @RequestParam(required = false) String conditionColumn,
            @RequestParam(required = false) String conditionValue,
            @RequestParam(required = false, defaultValue = "id") String sort,
            @RequestParam(required = false, defaultValue = "asc") String order,
            HttpServletResponse response) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("conditionColumn", conditionColumn);
        params.put("conditionValue", conditionValue);
        params.put("sort", sort);
        params.put("order", order);

        // 获取列信息
        List<Map<String, Object>> columns = commonService.getTableColumns(params);
        // 获取数据
        List<Map<String, Object>> dataList = commonService.selectAllForExport(params);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(tableName);
        // 表头
        Row headerRow = sheet.createRow(0);
        List<String> colNames = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            String comment = columns.get(i).get("COLUMN_COMMENT") != null
                    ? columns.get(i).get("COLUMN_COMMENT").toString() : columns.get(i).get("COLUMN_NAME").toString();
            headerRow.createCell(i).setCellValue(comment);
            colNames.add(columns.get(i).get("COLUMN_NAME").toString());
        }
        // 数据行
        for (int r = 0; r < dataList.size(); r++) {
            Row row = sheet.createRow(r + 1);
            for (int c = 0; c < colNames.size(); c++) {
                Object val = dataList.get(r).get(colNames.get(c));
                row.createCell(c).setCellValue(val != null ? val.toString() : "");
            }
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" +
                URLEncoder.encode(tableName + ".xlsx", "UTF-8"));
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    /**
     * 通用Excel导入
     */
    @RequestMapping("/importExcel/{tableName}")
    public R importExcel(@PathVariable("tableName") String tableName,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ExcelImportUtil.importExcel(commonService, tableName, file);
    }

    /**
     * 通用打印/单条数据导出
     */
    @IgnoreAuth
    @RequestMapping("/print/{tableName}/{id}")
    public R print(@PathVariable("tableName") String tableName, @PathVariable("id") Long id) {
        Map<String, Object> params = new HashMap<>();
        params.put("table", toTableName(tableName));
        params.put("column", "id");
        params.put("columnValue", id);
        Map<String, Object> record = commonService.getFollowByOption(params);
        if (record == null) return R.error("记录不存在");
        // 获取列注释作为中文标签
        List<Map<String, Object>> columns = commonService.getTableColumns(
                new HashMap<String, Object>() {{ put("table", toTableName(tableName)); }});
        Map<String, String> colComments = new LinkedHashMap<>();
        for (Map<String, Object> col : columns) {
            String name = col.get("COLUMN_NAME").toString();
            String comment = col.get("COLUMN_COMMENT") != null ? col.get("COLUMN_COMMENT").toString() : name;
            if (record.containsKey(name) && record.get(name) != null) {
                colComments.put(comment, record.get(name).toString());
            }
        }
        return R.ok().put("data", colComments);
    }

    /**
     * 通用批量删除
     */
    @RequestMapping("/batchDelete/{tableName}")
    public R batchDelete(@PathVariable("tableName") String tableName, @RequestBody Map<String, Object> map) {
        map.put("tableName", toTableName(tableName));
        if (map.containsKey("csuConditionColumn")) {
            map.put("csuConditionColumn", toTableName(map.get("csuConditionColumn").toString()));
        }
        commonService.deleteColumn(map);
        return R.ok("批量删除完成");
    }

    /**
     * 发送通知消息
     */
    @RequestMapping("/sendNotice")
    public R sendNotice(@RequestBody Map<String, Object> map) {
        ApplicationMessage msg = new ApplicationMessage();
        msg.setType(map.get("type") != null ? map.get("type").toString() : "SYSTEM_NOTICE");
        msg.setContent(map.get("content") != null ? map.get("content").toString() : "");
        msg.setSendtime(new Date());
        if (map.get("role") != null && "academic".equals(map.get("role").toString())) {
            messageProducer.sendToAcademic(msg);
        } else {
            messageProducer.sendToCounselor(msg);
        }
        return R.ok("通知已发送");
    }

    /**
     * 获取通知列表(从Redis或数据库)
     */
    @RequestMapping("/notice/list")
    public R noticeList(HttpServletRequest request) {
        // 基于session角色的简单通知查询
        List<Map<String, Object>> notices = new ArrayList<>();
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        Map<String, Object> n1 = new HashMap<>();
        n1.put("title", "系统通知");
        n1.put("content", role + "您好，欢迎使用奖助学金管理系统");
        n1.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        notices.add(n1);
        return R.ok().put("data", notices);
    }

    /**
     * 通用数据统计概览
     */
    @IgnoreAuth
    @RequestMapping("/dashboard/{tableName}")
    public R dashboard(@PathVariable("tableName") String tableName) {
        Map<String, Object> result = new LinkedHashMap<>();
        // 总记录数
        Map<String, Object> countParams = new HashMap<>();
        countParams.put("table", toTableName(tableName));
        countParams.put("column", "id");
        Map<String, Object> calResult = commonService.selectCal(countParams);
        result.put("total", calResult.get("sum") != null ? calResult.get("sum") : 0);

        // 本月新增
        result.put("tableName", tableName);
        return R.ok().put("data", result);
    }

    /**
     * MySQL数据库导出
     */
    @RequestMapping("/mysqldump")
    public void exportDatabaseTool(HttpServletResponse response) throws InterruptedException {
        String fileName = "mysql.dmp";
        try {
            Runtime runtime = Runtime.getRuntime();
            String path = "/usr/bin/";
            String cmd = "mysqldump -h127.0.0.1 -uroot -P3306 -p123456 springboot3w7p13w26";
            cmd = path + "/" + cmd;
            Process process = runtime.exec(cmd);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024*4];
            int n = 0;
            while (-1 != (n = process.getInputStream().read(buffer))) {
                output.write(buffer, 0, n);
            }
            response.reset();
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName+"\"");
            response.setHeader("Cache-Control", "no-cache");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setContentType("application/octet-stream; charset=UTF-8");
            IOUtils.write(output.toByteArray(), response.getOutputStream());
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

}

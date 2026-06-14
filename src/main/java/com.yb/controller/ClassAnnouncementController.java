package com.yb.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.entity.ClassAnnouncementEntity;
import com.yb.entity.view.ClassAnnouncementView;
import com.yb.service.ClassAnnouncementService;
import com.yb.utils.*;

@RestController
@RequestMapping("/classAnnouncement")
public class ClassAnnouncementController extends BaseController<ClassAnnouncementEntity, ClassAnnouncementService> {

    @Autowired
    private ClassAnnouncementService banjigonggaoService;

    @Override
    protected String getTableName() {
        return "class_announcement";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ClassAnnouncementEntity banjigonggao,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("counselor")) {
            banjigonggao.setCounselorAccount((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<ClassAnnouncementEntity> ew = new QueryWrapper<>();
        PageUtils page = banjigonggaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, banjigonggao), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ClassAnnouncementEntity banjigonggao,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date publishTimestart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date publishTimeend,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date reverseTimestart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date reverseTimeend,
            HttpServletRequest request) {
        QueryWrapper<ClassAnnouncementEntity> ew = new QueryWrapper<>();
        if (publishTimestart != null) ew.ge("publish_time", publishTimestart);
        if (publishTimeend != null) ew.le("publish_time", publishTimeend);
        if (reverseTimestart != null) ew.ge("reverse_time", reverseTimestart);
        if (reverseTimeend != null) ew.le("reverse_time", reverseTimeend);
        PageUtils page = banjigonggaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, banjigonggao), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ClassAnnouncementEntity banjigonggao) {
        QueryWrapper<ClassAnnouncementEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(banjigonggao, "class_announcement"));
        return R.ok().put("data", banjigonggaoService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ClassAnnouncementEntity banjigonggao) {
        QueryWrapper<ClassAnnouncementEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(banjigonggao, "class_announcement"));
        ClassAnnouncementView view = banjigonggaoService.selectView(ew);
        return R.ok("查询班级公告成功").put("data", view);
    }
}

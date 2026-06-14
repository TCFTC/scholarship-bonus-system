package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.SchoolClassEntity;
import com.yb.service.SchoolClassService;
import com.yb.utils.DeSensUtil;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.R;

/**
 * 班级
 * 后端接口
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@RestController
@RequestMapping("/schoolClass")
public class SchoolClassController extends BaseController<SchoolClassEntity, SchoolClassService> {

    @Autowired
    private SchoolClassService schoolClassService;

    @Override
    protected String getTableName() {
        return "school_class";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, SchoolClassEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SchoolClassEntity> ew = new QueryWrapper<>();
        PageUtils page = schoolClassService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, SchoolClassEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SchoolClassEntity> ew = new QueryWrapper<>();
        PageUtils page = schoolClassService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }
}

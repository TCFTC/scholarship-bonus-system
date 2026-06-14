package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.DepartmentInfoEntity;
import com.yb.entity.view.DepartmentInfoView;
import com.yb.service.DepartmentInfoService;
import com.yb.utils.DeSensUtil;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.R;

/**
 * 院系信息
 * 后端接口
 */
@RestController
@RequestMapping("/departmentInfo")
public class DepartmentInfoController extends BaseController<DepartmentInfoEntity, DepartmentInfoService> {

    @Autowired
    private DepartmentInfoService yuanxixinxiService;

    @Override
    protected String getTableName() {
        return "department_info";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, DepartmentInfoEntity entity,
            HttpServletRequest request) {
        QueryWrapper<DepartmentInfoEntity> ew = new QueryWrapper<>();
        PageUtils page = yuanxixinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, DepartmentInfoEntity entity,
            HttpServletRequest request) {
        QueryWrapper<DepartmentInfoEntity> ew = new QueryWrapper<>();
        PageUtils page = yuanxixinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(DepartmentInfoEntity yuanxixinxi) {
        QueryWrapper<DepartmentInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yuanxixinxi, "department_info"));
        return R.ok().put("data", yuanxixinxiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(DepartmentInfoEntity yuanxixinxi) {
        QueryWrapper<DepartmentInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yuanxixinxi, "department_info"));
        DepartmentInfoView view = yuanxixinxiService.selectView(ew);
        return R.ok("查询院系信息成功").put("data", view);
    }
}

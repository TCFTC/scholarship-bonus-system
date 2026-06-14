package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.SysLog;
import com.yb.entity.SyslogEntity;
import com.yb.entity.view.SyslogView;
import com.yb.service.SyslogService;
import com.yb.utils.DeSensUtil;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.R;

/**
 * 系统日志
 * 后端接口
 */
@RestController
@RequestMapping("/syslog")
public class SyslogController extends BaseController<SyslogEntity, SyslogService> {

    @Autowired
    private SyslogService syslogService;

    @Override
    protected String getTableName() {
        return "syslog";
    }

    @RequestMapping("/lists")
    public R lists(SyslogEntity syslog) {
        QueryWrapper<SyslogEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(syslog, "syslog"));
        return R.ok().put("data", syslogService.selectListView(ew));
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, SyslogEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SyslogEntity> ew = new QueryWrapper<>();
        PageUtils page = syslogService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, SyslogEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SyslogEntity> ew = new QueryWrapper<>();
        PageUtils page = syslogService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/query")
    public R query(SyslogEntity syslog) {
        QueryWrapper<SyslogEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(syslog, "syslog"));
        SyslogView view = syslogService.selectView(ew);
        return R.ok("查询系统日志成功").put("data", view);
    }
}

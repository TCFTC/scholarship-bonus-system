package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.*;
import com.yb.service.*;
import com.yb.utils.*;

@RestController
@RequestMapping("/smartScreening")
public class SmartScreeningController extends BaseController<SmartScreeningEntity, SmartScreeningService> {

    @Autowired
    private SmartScreeningService smartScreeningService;
    @Autowired
    private com.yb.job.SmartScreeningJobService smartScreeningJobService;

    @Override
    protected String getTableName() {
        return "screening_result";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, SmartScreeningEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SmartScreeningEntity> ew = new QueryWrapper<>();
        PageUtils page = smartScreeningService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, SmartScreeningEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SmartScreeningEntity> ew = new QueryWrapper<>();
        PageUtils page = smartScreeningService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(SmartScreeningEntity entity) {
        QueryWrapper<SmartScreeningEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "screening_result"));
        return R.ok().put("data", smartScreeningService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(SmartScreeningEntity entity) {
        QueryWrapper<SmartScreeningEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "screening_result"));
        return R.ok("查询筛查结果成功").put("data", smartScreeningService.selectView(ew));
    }

    /**
     * 执行智能筛查 - 依据成绩、学籍、违纪记录自动过滤
     */
    @RequestMapping("/runScreening")
    @SysLog("执行智能筛查")
    public R runScreening(HttpServletRequest request) {
        Map<String, Object> summary = smartScreeningJobService.runFullScreening();
        return R.ok("筛查完成：合格" + summary.get("passCount") + "人，不合格" + summary.get("failCount") + "人")
                .put("data", summary);
    }

    @RequestMapping("/delete")
    @SysLog("删除筛查结果")
    public R delete(@RequestBody Long[] ids) {
        smartScreeningService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }
}

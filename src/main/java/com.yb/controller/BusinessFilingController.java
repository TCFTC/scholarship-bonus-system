package com.yb.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.BusinessFilingEntity;
import com.yb.service.BusinessFilingService;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.annotation.IgnoreAuth;
import com.yb.utils.R;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 全业务数据备案记录
 */
@RestController
@RequestMapping("/businessFiling")
public class BusinessFilingController extends BaseController<BusinessFilingEntity, BusinessFilingService> {

    @Autowired
    private BusinessFilingService businessFilingService;

    @Override
    protected String getTableName() {
        return "business_filing";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, BusinessFilingEntity entity,
            HttpServletRequest request) {
        QueryWrapper<BusinessFilingEntity> ew = new QueryWrapper<>();
        PageUtils page = new PageUtils(businessFilingService.page(
                new Query<BusinessFilingEntity>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params)));
        return R.ok().put("data", page);
    }

    /**
     * 前台：学生查看教务处备案记录
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, BusinessFilingEntity entity,
            HttpServletRequest request) {
        QueryWrapper<BusinessFilingEntity> ew = new QueryWrapper<>();
        PageUtils page = new PageUtils(businessFilingService.page(
                new Query<BusinessFilingEntity>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params)));
        return R.ok().put("data", page);
    }
}

package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.entity.SmsVerificationCodeEntity;
import com.yb.entity.view.SmsVerificationCodeView;
import com.yb.service.SmsVerificationCodeService;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.R;

@RestController
@RequestMapping("/smsVerificationCode")
public class SmsVerificationCodeController extends BaseController<SmsVerificationCodeEntity, SmsVerificationCodeService> {

    @Autowired
    private SmsVerificationCodeService smsregistercodeService;

    @Override
    protected String getTableName() {
        return "sms_verification_code";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, SmsVerificationCodeEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SmsVerificationCodeEntity> ew = new QueryWrapper<>();
        PageUtils page = smsregistercodeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, SmsVerificationCodeEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SmsVerificationCodeEntity> ew = new QueryWrapper<>();
        PageUtils page = smsregistercodeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(SmsVerificationCodeEntity smsregistercode) {
        QueryWrapper<SmsVerificationCodeEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(smsregistercode, "sms_verification_code"));
        return R.ok().put("data", smsregistercodeService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(SmsVerificationCodeEntity smsregistercode) {
        QueryWrapper<SmsVerificationCodeEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(smsregistercode, "sms_verification_code"));
        SmsVerificationCodeView view = smsregistercodeService.selectView(ew);
        return R.ok("查询短信验证码成功").put("data", view);
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, SmsVerificationCodeEntity smsregistercode,
            HttpServletRequest request, String pre) {
        QueryWrapper<SmsVerificationCodeEntity> ew = new QueryWrapper<>();
        params.put("sort", "click_time");
        params.put("order", "desc");
        PageUtils page = smsregistercodeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, smsregistercode), params), params));
        return R.ok().put("data", page);
    }
}

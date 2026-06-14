package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.BusinessInfoEntity;
import com.yb.entity.StoreupEntity;
import com.yb.entity.view.StoreupView;
import com.yb.service.BusinessInfoService;
import com.yb.service.StoreupService;
import com.yb.utils.*;

@RestController
@RequestMapping("/storeup")
public class StoreupController extends BaseController<StoreupEntity, StoreupService> {

    @Autowired
    private StoreupService storeupService;

    @Autowired
    private BusinessInfoService businessInfoService;

    @Override
    protected String getTableName() {
        return "storeup";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, StoreupEntity storeup,
            HttpServletRequest request) {
        applyLegacyParams(params, storeup, request);
        if (!"管理员".equals(String.valueOf(request.getSession().getAttribute("role")))) {
            Object sessionUserId = request.getSession().getAttribute("userId");
            if (sessionUserId != null) {
                storeup.setUserId(Long.valueOf(sessionUserId.toString()));
            }
        }
        QueryWrapper<StoreupEntity> ew = new QueryWrapper<>();
        PageUtils page = storeupService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, storeup), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增收藏表")
    public R save(@RequestBody StoreupEntity storeup, HttpServletRequest request) {
        return persistStoreup(storeup, request);
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增收藏")
    public R add(@RequestBody StoreupEntity storeup, HttpServletRequest request) {
        return persistStoreup(storeup, request);
    }

    @Override
    @RequestMapping("/update")
    @Transactional
    @IgnoreAuth
    public R update(@RequestBody StoreupEntity storeup, HttpServletRequest request) {
        storeupService.updateById(storeup);
        return R.ok();
    }

    @Override
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, StoreupEntity storeup,
            HttpServletRequest request) {
        applyLegacyParams(params, storeup, request);
        QueryWrapper<StoreupEntity> ew = new QueryWrapper<>();
        PageUtils page = storeupService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, storeup), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(StoreupEntity storeup) {
        QueryWrapper<StoreupEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(storeup, "storeup"));
        return R.ok().put("data", storeupService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(StoreupEntity storeup) {
        QueryWrapper<StoreupEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(storeup, "storeup"));
        StoreupView view = storeupService.selectView(ew);
        return R.ok("查询收藏表成功").put("data", view);
    }

    @Override
    @RequestMapping("/delete")
    @Transactional
    @SysLog("删除收藏")
    public R delete(@RequestBody Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("请选择要删除的记录");
        }
        for (Long id : ids) {
            StoreupEntity storeup = storeupService.getById(id);
            if (storeup == null) {
                continue;
            }
            storeupService.removeById(id);
            adjustStoreupCount(storeup.getTableName(), storeup.getRefId(), -1);
        }
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, StoreupEntity storeup,
            HttpServletRequest request, String pre) {
        QueryWrapper<StoreupEntity> ew = new QueryWrapper<>();
        params.put("sort", "add_time");
        params.put("order", "desc");
        PageUtils page = storeupService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, storeup), params), params));
        return R.ok().put("data", page);
    }

    private R persistStoreup(StoreupEntity storeup, HttpServletRequest request) {
        prepareStoreupForSave(storeup, request);
        if (storeup.getUserId() == null) {
            return R.error("请先登录后再收藏");
        }
        if (storeup.getRefId() == null) {
            return R.error("收藏目标无效");
        }
        if (StringUtils.isBlank(storeup.getTableName())) {
            return R.error("收藏来源无效");
        }
        if (StringUtils.isBlank(storeup.getName())) {
            return R.error("收藏名称不能为空");
        }

        String type = StringUtils.defaultIfBlank(storeup.getType(), "1");
        storeup.setType(type);

        long exists = storeupService.count(new QueryWrapper<StoreupEntity>()
                .eq("user_id", storeup.getUserId())
                .eq("ref_id", storeup.getRefId())
                .eq("table_name", storeup.getTableName())
                .eq("type", type));
        if (exists > 0) {
            StoreupEntity existing = storeupService.getOne(new QueryWrapper<StoreupEntity>()
                    .eq("user_id", storeup.getUserId())
                    .eq("ref_id", storeup.getRefId())
                    .eq("table_name", storeup.getTableName())
                    .eq("type", type)
                    .last("LIMIT 1"));
            return R.ok().put("data", existing != null ? existing.getId() : null);
        }

        storeupService.save(storeup);
        adjustStoreupCount(storeup.getTableName(), storeup.getRefId(), 1);
        return R.ok().put("data", storeup.getId());
    }

    private void prepareStoreupForSave(StoreupEntity storeup, HttpServletRequest request) {
        if (storeup.getUserId() == null) {
            Object sessionUserId = request.getSession().getAttribute("userId");
            if (sessionUserId != null) {
                storeup.setUserId(Long.valueOf(sessionUserId.toString()));
            }
        }
        if (storeup.getType() != null) {
            storeup.setType(String.valueOf(storeup.getType()));
        }
        if (storeup.getAddTime() == null) {
            storeup.setAddTime(new Date());
        }
        storeup.setTableName(normalizeTableName(storeup.getTableName()));
    }

    private void applyLegacyParams(Map<String, Object> params, StoreupEntity storeup,
            HttpServletRequest request) {
        if (storeup.getUserId() == null) {
            Long userId = pickLong(params, "userid", "userId", "user_id");
            if (userId == null) {
                Object sessionUserId = request.getSession().getAttribute("userId");
                if (sessionUserId != null) {
                    userId = Long.valueOf(sessionUserId.toString());
                }
            }
            storeup.setUserId(userId);
        }
        if (storeup.getRefId() == null) {
            storeup.setRefId(pickLong(params, "refid", "refId", "ref_id"));
        }
        if (StringUtils.isBlank(storeup.getTableName())) {
            storeup.setTableName(normalizeTableName(pickString(params, "tablename", "tableName", "table_name")));
        }
        if (storeup.getType() != null) {
            storeup.setType(String.valueOf(storeup.getType()));
        } else {
            String type = pickString(params, "type");
            if (type != null) {
                storeup.setType(type);
            }
        }
    }

    private void adjustStoreupCount(String tableName, Long refId, int delta) {
        if (refId == null || StringUtils.isBlank(tableName) || delta == 0) {
            return;
        }
        String normalized = normalizeTableName(tableName);
        if (!"businessInfo".equals(normalized)) {
            return;
        }
        BusinessInfoEntity businessInfo = businessInfoService.getById(refId);
        if (businessInfo == null) {
            return;
        }
        int current = businessInfo.getStoreupCount() != null ? businessInfo.getStoreupCount() : 0;
        businessInfo.setStoreupCount(Math.max(0, current + delta));
        businessInfoService.updateById(businessInfo);
    }

    private static String normalizeTableName(String tableName) {
        if (StringUtils.isBlank(tableName)) {
            return tableName;
        }
        if ("yewuxinxi".equalsIgnoreCase(tableName) || "business_info".equalsIgnoreCase(tableName)) {
            return "businessInfo";
        }
        return tableName.trim();
    }

    private static Long pickLong(Map<String, Object> params, String... keys) {
        for (String key : keys) {
            Object value = params.get(key);
            if (value == null || StringUtils.isBlank(String.valueOf(value))) {
                continue;
            }
            try {
                return Long.valueOf(String.valueOf(value));
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private static String pickString(Map<String, Object> params, String... keys) {
        for (String key : keys) {
            Object value = params.get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }
}

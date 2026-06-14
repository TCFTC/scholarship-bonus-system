package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.SystemnoticeEntity;
import com.yb.entity.view.SystemnoticeView;
import com.yb.service.SystemnoticeService;
import com.yb.utils.DeSensUtil;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.SessionUtil;

@RestController
@RequestMapping("/systemnotice")
public class SystemnoticeController extends BaseController<SystemnoticeEntity, SystemnoticeService> {

    @Autowired
    private SystemnoticeService systemnoticeService;

    @Override
    protected String getTableName() {
        return "systemnotice";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, SystemnoticeEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        // 管理端「系统公告」仅展示全员滚动公告，不含业务私信通知
        ew.eq("target_role", "all");
        ew.and(w -> w.isNull("target_user_id").or().eq("target_user_id", ""));
        PageUtils page = systemnoticeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("后台新增数据")
    public R save(@RequestBody SystemnoticeEntity entity, HttpServletRequest request) {
        normalizeBannerNotice(entity);
        systemnoticeService.save(entity);
        return R.ok();
    }

    @Override
    @RequestMapping("/add")
    public R add(@RequestBody SystemnoticeEntity entity, HttpServletRequest request) {
        normalizeBannerNotice(entity);
        systemnoticeService.save(entity);
        return R.ok();
    }

    @Override
    @RequestMapping("/update")
    public R update(@RequestBody SystemnoticeEntity entity, HttpServletRequest request) {
        normalizeBannerNotice(entity);
        systemnoticeService.updateById(entity);
        return R.ok();
    }

    /**
     * 顶部滚动公告（全员可见，无需登录）
     */
    @IgnoreAuth
    @RequestMapping("/banners")
    public R banners() {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        ew.eq("target_role", "all");
        ew.and(w -> w.isNull("target_user_id").or().eq("target_user_id", ""));
        ew.and(w -> w.isNull("status").or().eq("status", "").or().eq("status", "active"));
        ew.orderByDesc("publish_date", "add_time");
        ew.last("LIMIT 20");
        List<SystemnoticeEntity> list = systemnoticeService.list(ew);
        return R.ok().put("data", list);
    }

    private void normalizeBannerNotice(SystemnoticeEntity entity) {
        entity.setTargetRole("all");
        entity.setTargetUserId(null);
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus("active");
        }
        if (StringUtils.isBlank(entity.getTitle())) {
            entity.setTitle("系统公告");
        }
        if (entity.getPublishDate() == null) {
            entity.setPublishDate(new Date());
        }
    }

    @Override
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, SystemnoticeEntity entity,
            HttpServletRequest request) {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        PageUtils page = systemnoticeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(SystemnoticeEntity systemnotice) {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(systemnotice, "systemnotice"));
        return R.ok().put("data", systemnoticeService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(SystemnoticeEntity systemnotice) {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(systemnotice, "systemnotice"));
        SystemnoticeView view = systemnoticeService.selectView(ew);
        return R.ok("查询系统公告成功").put("data", view);
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, SystemnoticeEntity systemnotice,
            HttpServletRequest request, String pre) {
        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        params.put("sort", "click_time");
        params.put("order", "desc");
        PageUtils page = systemnoticeService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, systemnotice), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 按角色查询个人通知（不含顶部滚动公告 id=1）
     */
    @RequestMapping("/myNotices")
    public R myNotices(HttpServletRequest request,
                       @RequestParam(required = false) String targetUserId) {
        String role = SessionUtil.getTableName(request);
        String wsRole = roleToWsRole(role);
        String username = SessionUtil.getUsername(request);

        if (StringUtils.isBlank(targetUserId) && StringUtils.isNotBlank(username)) {
            if ("student".equals(role) || "xuesheng".equals(role) || "counselor".equals(role)
                    || "academic_affairs".equals(role) || "academicAffairs".equals(role)) {
                targetUserId = username;
            }
        }

        QueryWrapper<SystemnoticeEntity> ew = new QueryWrapper<>();
        // 排除顶部滚动公告（target_role=all）
        ew.ne("target_role", "all");
        // 管理员可查看全部业务通知（不含滚动公告）
        if ("users".equals(role)) {
            ew.isNotNull("target_role");
        } else {
            final String userId = StringUtils.trimToEmpty(targetUserId);
            ew.eq("target_role", wsRole);
            ew.nested(n -> {
                n.isNull("target_user_id").or().eq("target_user_id", "");
                if (StringUtils.isNotBlank(userId)) {
                    n.or().eq("target_user_id", userId);
                }
            });
        }
        ew.orderByDesc("add_time");
        ew.last("LIMIT 50");
        List<SystemnoticeEntity> list = systemnoticeService.list(ew);
        return R.ok().put("data", list);
    }

    @RequestMapping("/markRead")
    public R markRead(@RequestParam Long id, HttpServletRequest request) {
        SystemnoticeEntity notice = systemnoticeService.getById(id);
        if (notice == null || "all".equals(notice.getTargetRole())) {
            return R.error("通知不存在");
        }
        if (!canAccessNotice(notice, request)) {
            return R.error("无权操作该通知");
        }
        notice.setIsRead(1);
        systemnoticeService.updateById(notice);
        return R.ok();
    }

    @RequestMapping("/deleteNotice")
    public R deleteNotice(@RequestParam Long id, HttpServletRequest request) {
        SystemnoticeEntity notice = systemnoticeService.getById(id);
        if (notice == null || "all".equals(notice.getTargetRole())) {
            return R.error("通知不存在");
        }
        if (!canAccessNotice(notice, request)) {
            return R.error("无权删除该通知");
        }
        systemnoticeService.removeById(id);
        return R.ok();
    }

    private boolean canAccessNotice(SystemnoticeEntity notice, HttpServletRequest request) {
        String role = SessionUtil.getTableName(request);
        String wsRole = roleToWsRole(role);
        String username = SessionUtil.getUsername(request);
        if ("users".equals(role)) {
            return true;
        }
        if (!wsRole.equals(notice.getTargetRole())) {
            return false;
        }
        if (StringUtils.isBlank(notice.getTargetUserId())) {
            return true;
        }
        return StringUtils.isNotBlank(username) && username.equals(notice.getTargetUserId());
    }

    private String roleToWsRole(String tableName) {
        if (tableName == null) {
            return "";
        }
        switch (tableName) {
            case "counselor": return "counselor";
            case "academicAffairs":
            case "academic_affairs": return "academic_affairs";
            case "student":
            case "xuesheng": return "student";
            case "users": return "users";
            default: return tableName;
        }
    }
}

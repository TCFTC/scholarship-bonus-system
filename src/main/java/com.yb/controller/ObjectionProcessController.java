package com.yb.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ObjectionProcessEntity;
import com.yb.entity.view.ObjectionProcessView;
import com.yb.service.ObjectionProcessService;
import com.yb.utils.*;

/**
 * 异议处理
 * 后端接口
 */
@RestController
@RequestMapping("/objectionProcess")
public class ObjectionProcessController extends BaseController<ObjectionProcessEntity, ObjectionProcessService> {

    @Autowired
    private ObjectionProcessService yiyichuliService;

    @Override
    protected String getTableName() {
        return "objection_process";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ObjectionProcessEntity yiyichuli,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            yiyichuli.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        if (tableName.equals("counselor")) {
            yiyichuli.setCounselorAccount((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<ObjectionProcessEntity> ew = new QueryWrapper<>();
        PageUtils page = yiyichuliService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yiyichuli), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ObjectionProcessEntity yiyichuli,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date shensushijianstart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date shensushijianend,
            HttpServletRequest request) {
        QueryWrapper<ObjectionProcessEntity> ew = new QueryWrapper<>();
        if (shensushijianstart != null) ew.ge("appealTime", shensushijianstart);
        if (shensushijianend != null) ew.le("appealTime", shensushijianend);
        PageUtils page = yiyichuliService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yiyichuli), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ObjectionProcessEntity yiyichuli) {
        QueryWrapper<ObjectionProcessEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yiyichuli, "objection_process"));
        return R.ok().put("data", yiyichuliService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ObjectionProcessEntity yiyichuli) {
        QueryWrapper<ObjectionProcessEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(yiyichuli, "objection_process"));
        ObjectionProcessView view = yiyichuliService.selectView(ew);
        return R.ok("查询异议处理成功").put("data", view);
    }

    @RequestMapping("/shBatch")
    @Transactional
    @SysLog("审核异议处理")
    public R shBatch(@RequestBody Long[] ids, @RequestParam String auditStatus, @RequestParam String auditReply) {
        List<ObjectionProcessEntity> list = new ArrayList<>();
        for (Long id : ids) {
            ObjectionProcessEntity entity = yiyichuliService.getById(id);
            entity.setAuditStatus(auditStatus);
            entity.setAuditReply(auditReply);
            list.add(entity);
        }
        yiyichuliService.updateBatchById(list);
        return R.ok();
    }
}

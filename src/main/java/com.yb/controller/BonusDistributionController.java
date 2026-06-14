package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.BonusDistributionEntity;
import com.yb.service.BonusDistributionService;
import com.yb.utils.*;

@RestController
@RequestMapping("/bonusDistribution")
public class BonusDistributionController extends BaseController<BonusDistributionEntity, BonusDistributionService> {

    @Autowired
    private BonusDistributionService bonusDistributionService;

    @Override
    protected String getTableName() {
        return "bonus_distribution";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, BonusDistributionEntity entity,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("student")) {
            entity.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<BonusDistributionEntity> ew = new QueryWrapper<>();
        ew.orderByDesc("add_time");
        PageUtils page = bonusDistributionService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, BonusDistributionEntity entity,
            HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";
        if (tableName.equals("student")) {
            entity.setStudentNo((String) request.getSession().getAttribute("username"));
        }
        QueryWrapper<BonusDistributionEntity> ew = new QueryWrapper<>();
        ew.orderByDesc("add_time");
        PageUtils page = bonusDistributionService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(BonusDistributionEntity entity) {
        QueryWrapper<BonusDistributionEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "bonus_distribution"));
        ew.orderByDesc("add_time");
        return R.ok().put("data", bonusDistributionService.selectListView(ew));
    }

    /**
     * 学生查看自己的奖金发放信息
     */
    @RequestMapping("/myBonus")
    public R myBonus(HttpServletRequest request) {
        String username = request.getSession().getAttribute("username") != null
                ? request.getSession().getAttribute("username").toString() : "";
        List<BonusDistributionEntity> list = bonusDistributionService.list(
                new QueryWrapper<BonusDistributionEntity>()
                        .eq("student_no", username)
                        .orderByDesc("add_time"));
        return R.ok().put("data", list);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增奖金发放")
    public R save(@RequestBody BonusDistributionEntity entity, HttpServletRequest request) {
        bonusDistributionService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/update")
    @SysLog("修改奖金发放")
    public R update(@RequestBody BonusDistributionEntity entity, HttpServletRequest request) {
        Object sessionTable = request.getSession().getAttribute("tableName");
        if (sessionTable != null && "student".equals(sessionTable.toString())) {
            String username = (String) request.getSession().getAttribute("username");
            BonusDistributionEntity existing = bonusDistributionService.getById(entity.getId());
            if (existing == null) {
                return R.error("记录不存在");
            }
            if (username == null || !username.equals(existing.getStudentNo())) {
                return R.error("无权修改该记录");
            }
            BonusDistributionEntity patch = new BonusDistributionEntity();
            patch.setId(existing.getId());
            patch.setBankCardNo(entity.getBankCardNo());
            patch.setBankName(entity.getBankName());
            patch.setCardHolderName(entity.getCardHolderName());
            bonusDistributionService.updateById(patch);
            return R.ok();
        }
        bonusDistributionService.updateById(entity);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除奖金发放")
    public R delete(@RequestBody Long[] ids) {
        bonusDistributionService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }
}

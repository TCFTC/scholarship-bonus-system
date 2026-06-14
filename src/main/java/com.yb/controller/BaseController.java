package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.utils.DeSensUtil;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.utils.R;

public abstract class BaseController<E, S extends IService<E>> {

    @Autowired
    protected S baseService;

    protected abstract String getTableName();

    /**
     * 后台列表 - 子类需添加 @RequestMapping("/page") 覆盖
     */
    public R page(@RequestParam Map<String, Object> params, E entity, HttpServletRequest request) {
        QueryWrapper<E> ew = new QueryWrapper<>();
        Page<E> mpPage = baseService.page(new Query<E>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(new PageUtils(mpPage), deSens);
        return R.ok().put("data", new PageUtils(mpPage));
    }

    /**
     * 前台列表 - 子类需添加 @RequestMapping("/list") 覆盖
     */
    public R list(@RequestParam Map<String, Object> params, E entity, HttpServletRequest request) {
        QueryWrapper<E> ew = new QueryWrapper<>();
        Page<E> mpPage = baseService.page(new Query<E>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(new PageUtils(mpPage), deSens);
        return R.ok().put("data", new PageUtils(mpPage));
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        E entity = baseService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    /**
     * 前台详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        E entity = baseService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(entity, deSens);
        return R.ok().put("data", entity);
    }

    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("后台新增数据")
    public R save(@RequestBody E entity, HttpServletRequest request) {
        baseService.save(entity);
        return R.ok();
    }

    /**
     * 前台保存
     */
    @RequestMapping("/add")
    @SysLog("前台新增数据")
    public R add(@RequestBody E entity, HttpServletRequest request) {
        baseService.save(entity);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改数据")
    public R update(@RequestBody E entity, HttpServletRequest request) {
        baseService.updateById(entity);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除数据")
    public R delete(@RequestBody Long[] ids) {
        baseService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 总数量
     */
    @RequestMapping("/count")
    public R count(@RequestParam Map<String, Object> params, E entity, HttpServletRequest request) {
        QueryWrapper<E> ew = new QueryWrapper<>();
        long count = baseService.count(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", count);
    }
}

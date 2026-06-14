package com.yb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.service.BaseService;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import java.util.List;
import java.util.Map;

public abstract class BaseServiceImpl<D extends BaseMapper<E>, E> extends ServiceImpl<D, E> implements BaseService<E> {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<E> page = baseMapper.selectPage(new Query<E>(params).getPage(), new QueryWrapper<E>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<E> wrapper) {
        Page<E> page = baseMapper.selectPage(new Query<E>(params).getPage(), wrapper);
        return new PageUtils(page);
    }
}

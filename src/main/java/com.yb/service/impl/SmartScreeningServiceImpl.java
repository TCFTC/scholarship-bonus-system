package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.dao.SmartScreeningDao;
import com.yb.entity.SmartScreeningEntity;
import com.yb.service.SmartScreeningService;
import com.yb.entity.vo.SmartScreeningVO;
import com.yb.entity.view.SmartScreeningView;

@Service("smartScreeningService")
public class SmartScreeningServiceImpl extends ServiceImpl<SmartScreeningDao, SmartScreeningEntity> implements SmartScreeningService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<SmartScreeningEntity> page = baseMapper.selectPage(new Query<SmartScreeningEntity>(params).getPage(), new QueryWrapper<>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<SmartScreeningEntity> wrapper) {
        Page<SmartScreeningEntity> page = baseMapper.selectPage(new Query<SmartScreeningEntity>(params).getPage(), wrapper);
        Page<SmartScreeningView> pageVo = (Page<SmartScreeningView>) page.convert(SmartScreeningView::new);
        return new PageUtils(pageVo);
    }

    @Override
    public List<SmartScreeningVO> selectListVO(QueryWrapper<SmartScreeningEntity> wrapper) {
        return baseMapper.selectListVO(wrapper);
    }

    @Override
    public SmartScreeningVO selectVO(QueryWrapper<SmartScreeningEntity> wrapper) {
        return baseMapper.selectVO(wrapper);
    }

    @Override
    public List<SmartScreeningView> selectListView(QueryWrapper<SmartScreeningEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public SmartScreeningView selectView(QueryWrapper<SmartScreeningEntity> wrapper) {
        SmartScreeningEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) return new SmartScreeningView(entity);
        return null;
    }
}

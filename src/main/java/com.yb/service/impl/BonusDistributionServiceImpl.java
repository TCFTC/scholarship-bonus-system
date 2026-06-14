package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;

import com.yb.dao.BonusDistributionDao;
import com.yb.entity.BonusDistributionEntity;
import com.yb.service.BonusDistributionService;
import com.yb.entity.vo.BonusDistributionVO;
import com.yb.entity.view.BonusDistributionView;

@Service
public class BonusDistributionServiceImpl extends ServiceImpl<BonusDistributionDao, BonusDistributionEntity> implements BonusDistributionService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<BonusDistributionEntity> page = baseMapper.selectPage(new Query<BonusDistributionEntity>(params).getPage(), new QueryWrapper<BonusDistributionEntity>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<BonusDistributionEntity> wrapper) {
        Page<BonusDistributionEntity> page = baseMapper.selectPage(new Query<BonusDistributionEntity>(params).getPage(), wrapper);
        Page<BonusDistributionView> pageVo = (Page<BonusDistributionView>) page.convert(BonusDistributionView::new);
        return new PageUtils(pageVo);
    }

    @Override
    public List<BonusDistributionVO> selectListVO(QueryWrapper<BonusDistributionEntity> wrapper) {
        return baseMapper.selectListVO(wrapper);
    }

    @Override
    public BonusDistributionVO selectVO(QueryWrapper<BonusDistributionEntity> wrapper) {
        return baseMapper.selectVO(wrapper);
    }

    @Override
    public List<BonusDistributionView> selectListView(QueryWrapper<BonusDistributionEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public BonusDistributionView selectView(QueryWrapper<BonusDistributionEntity> wrapper) {
        BonusDistributionEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new BonusDistributionView(entity);
        } else {
            return null;
        }
    }
}

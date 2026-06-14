package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ComprehensiveRankingDao;
import com.yb.entity.ComprehensiveRankingEntity;
import com.yb.service.ComprehensiveRankingService;
import com.yb.entity.vo.ComprehensiveRankingVO;
import com.yb.entity.view.ComprehensiveRankingView;

@Service("zonghepaimingService")
public class ComprehensiveRankingServiceImpl extends ServiceImpl<ComprehensiveRankingDao, ComprehensiveRankingEntity> implements ComprehensiveRankingService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ComprehensiveRankingEntity> page = baseMapper.selectPage(new Query<ComprehensiveRankingEntity>(params).getPage(),new QueryWrapper<ComprehensiveRankingEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ComprehensiveRankingEntity> wrapper) {
        Page<ComprehensiveRankingEntity> page = baseMapper.selectPage(new Query<ComprehensiveRankingEntity>(params).getPage(),wrapper);
        Page<ComprehensiveRankingView> pageVo = (Page<ComprehensiveRankingView>)page.convert(ComprehensiveRankingView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ComprehensiveRankingVO> selectListVO(QueryWrapper<ComprehensiveRankingEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ComprehensiveRankingVO selectVO(QueryWrapper<ComprehensiveRankingEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ComprehensiveRankingView> selectListView(QueryWrapper<ComprehensiveRankingEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ComprehensiveRankingView selectView(QueryWrapper<ComprehensiveRankingEntity> wrapper) {
        ComprehensiveRankingEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ComprehensiveRankingView(entity);
        } else {
            return null;
        }
	}


}

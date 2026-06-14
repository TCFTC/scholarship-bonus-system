package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ExamScoreDao;
import com.yb.entity.ExamScoreEntity;
import com.yb.service.ExamScoreService;
import com.yb.entity.vo.ExamScoreVO;
import com.yb.entity.view.ExamScoreView;

@Service("kaoshichengjiService")
public class ExamScoreServiceImpl extends ServiceImpl<ExamScoreDao, ExamScoreEntity> implements ExamScoreService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ExamScoreEntity> page = baseMapper.selectPage(new Query<ExamScoreEntity>(params).getPage(),new QueryWrapper<ExamScoreEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ExamScoreEntity> wrapper) {
        Page<ExamScoreEntity> page = baseMapper.selectPage(new Query<ExamScoreEntity>(params).getPage(),wrapper);
        Page<ExamScoreView> pageVo = (Page<ExamScoreView>)page.convert(ExamScoreView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ExamScoreVO> selectListVO(QueryWrapper<ExamScoreEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ExamScoreVO selectVO(QueryWrapper<ExamScoreEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ExamScoreView> selectListView(QueryWrapper<ExamScoreEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ExamScoreView selectView(QueryWrapper<ExamScoreEntity> wrapper) {
        ExamScoreEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ExamScoreView(entity);
        } else {
            return null;
        }
	}


}

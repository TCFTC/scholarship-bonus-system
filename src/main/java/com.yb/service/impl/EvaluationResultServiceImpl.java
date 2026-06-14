package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.EvaluationResultDao;
import com.yb.entity.EvaluationResultEntity;
import com.yb.service.EvaluationResultService;
import com.yb.entity.vo.EvaluationResultVO;
import com.yb.entity.view.EvaluationResultView;

@Service("pingdingjieguoService")
public class EvaluationResultServiceImpl extends ServiceImpl<EvaluationResultDao, EvaluationResultEntity> implements EvaluationResultService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<EvaluationResultEntity> page = baseMapper.selectPage(new Query<EvaluationResultEntity>(params).getPage(),new QueryWrapper<EvaluationResultEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<EvaluationResultEntity> wrapper) {
        Page<EvaluationResultEntity> page = baseMapper.selectPage(new Query<EvaluationResultEntity>(params).getPage(),wrapper);
        Page<EvaluationResultView> pageVo = (Page<EvaluationResultView>)page.convert(EvaluationResultView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<EvaluationResultVO> selectListVO(QueryWrapper<EvaluationResultEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public EvaluationResultVO selectVO(QueryWrapper<EvaluationResultEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<EvaluationResultView> selectListView(QueryWrapper<EvaluationResultEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public EvaluationResultView selectView(QueryWrapper<EvaluationResultEntity> wrapper) {
        EvaluationResultEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new EvaluationResultView(entity);
        } else {
            return null;
        }
	}


}

package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.AcademicAffairsDao;
import com.yb.entity.AcademicAffairsEntity;
import com.yb.service.AcademicAffairsService;
import com.yb.entity.vo.AcademicAffairsVO;
import com.yb.entity.view.AcademicAffairsView;

@Service("jiaowuService")
public class AcademicAffairsServiceImpl extends ServiceImpl<AcademicAffairsDao, AcademicAffairsEntity> implements AcademicAffairsService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<AcademicAffairsEntity> page = baseMapper.selectPage(new Query<AcademicAffairsEntity>(params).getPage(),new QueryWrapper<AcademicAffairsEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<AcademicAffairsEntity> wrapper) {
        Page<AcademicAffairsEntity> page = baseMapper.selectPage(new Query<AcademicAffairsEntity>(params).getPage(),wrapper);
        Page<AcademicAffairsView> pageVo = (Page<AcademicAffairsView>)page.convert(AcademicAffairsView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<AcademicAffairsVO> selectListVO(QueryWrapper<AcademicAffairsEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public AcademicAffairsVO selectVO(QueryWrapper<AcademicAffairsEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<AcademicAffairsView> selectListView(QueryWrapper<AcademicAffairsEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public AcademicAffairsView selectView(QueryWrapper<AcademicAffairsEntity> wrapper) {
        AcademicAffairsEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new AcademicAffairsView(entity);
        } else {
            return null;
        }
	}


}

package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.SchoolClassDao;
import com.yb.entity.SchoolClassEntity;
import com.yb.service.SchoolClassService;
import com.yb.entity.vo.SchoolClassVO;
import com.yb.entity.view.SchoolClassView;

@Service("banjiService")
public class SchoolClassServiceImpl extends ServiceImpl<SchoolClassDao, SchoolClassEntity> implements SchoolClassService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<SchoolClassEntity> page = baseMapper.selectPage(new Query<SchoolClassEntity>(params).getPage(),new QueryWrapper<SchoolClassEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<SchoolClassEntity> wrapper) {
        Page<SchoolClassEntity> page = baseMapper.selectPage(new Query<SchoolClassEntity>(params).getPage(),wrapper);
        Page<SchoolClassView> pageVo = (Page<SchoolClassView>)page.convert(SchoolClassView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<SchoolClassVO> selectListVO(QueryWrapper<SchoolClassEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public SchoolClassVO selectVO(QueryWrapper<SchoolClassEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<SchoolClassView> selectListView(QueryWrapper<SchoolClassEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public SchoolClassView selectView(QueryWrapper<SchoolClassEntity> wrapper) {
        SchoolClassEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new SchoolClassView(entity);
        } else {
            return null;
        }
	}


}

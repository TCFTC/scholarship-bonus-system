package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ObjectionProcessDao;
import com.yb.entity.ObjectionProcessEntity;
import com.yb.service.ObjectionProcessService;
import com.yb.entity.vo.ObjectionProcessVO;
import com.yb.entity.view.ObjectionProcessView;

@Service("yiyichuliService")
public class ObjectionProcessServiceImpl extends ServiceImpl<ObjectionProcessDao, ObjectionProcessEntity> implements ObjectionProcessService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ObjectionProcessEntity> page = baseMapper.selectPage(new Query<ObjectionProcessEntity>(params).getPage(),new QueryWrapper<ObjectionProcessEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ObjectionProcessEntity> wrapper) {
        Page<ObjectionProcessEntity> page = baseMapper.selectPage(new Query<ObjectionProcessEntity>(params).getPage(),wrapper);
        Page<ObjectionProcessView> pageVo = (Page<ObjectionProcessView>)page.convert(ObjectionProcessView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ObjectionProcessVO> selectListVO(QueryWrapper<ObjectionProcessEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ObjectionProcessVO selectVO(QueryWrapper<ObjectionProcessEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ObjectionProcessView> selectListView(QueryWrapper<ObjectionProcessEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ObjectionProcessView selectView(QueryWrapper<ObjectionProcessEntity> wrapper) {
        ObjectionProcessEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ObjectionProcessView(entity);
        } else {
            return null;
        }
	}


}

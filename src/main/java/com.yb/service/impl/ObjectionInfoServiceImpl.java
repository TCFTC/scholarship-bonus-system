package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ObjectionInfoDao;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.service.ObjectionInfoService;
import com.yb.entity.vo.ObjectionInfoVO;
import com.yb.entity.view.ObjectionInfoView;

@Service("yiyixinxiService")
public class ObjectionInfoServiceImpl extends ServiceImpl<ObjectionInfoDao, ObjectionInfoEntity> implements ObjectionInfoService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ObjectionInfoEntity> page = baseMapper.selectPage(new Query<ObjectionInfoEntity>(params).getPage(),new QueryWrapper<ObjectionInfoEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ObjectionInfoEntity> wrapper) {
        Page<ObjectionInfoEntity> page = baseMapper.selectPage(new Query<ObjectionInfoEntity>(params).getPage(),wrapper);
        Page<ObjectionInfoView> pageVo = (Page<ObjectionInfoView>)page.convert(ObjectionInfoView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ObjectionInfoVO> selectListVO(QueryWrapper<ObjectionInfoEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ObjectionInfoVO selectVO(QueryWrapper<ObjectionInfoEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ObjectionInfoView> selectListView(QueryWrapper<ObjectionInfoEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ObjectionInfoView selectView(QueryWrapper<ObjectionInfoEntity> wrapper) {
        ObjectionInfoEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ObjectionInfoView(entity);
        } else {
            return null;
        }
	}


}

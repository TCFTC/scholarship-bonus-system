package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.SystemnoticeDao;
import com.yb.entity.SystemnoticeEntity;
import com.yb.service.SystemnoticeService;
import com.yb.entity.vo.SystemnoticeVO;
import com.yb.entity.view.SystemnoticeView;

@Service("systemnoticeService")
public class SystemnoticeServiceImpl extends ServiceImpl<SystemnoticeDao, SystemnoticeEntity> implements SystemnoticeService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<SystemnoticeEntity> page = baseMapper.selectPage(new Query<SystemnoticeEntity>(params).getPage(),new QueryWrapper<SystemnoticeEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<SystemnoticeEntity> wrapper) {
        Page<SystemnoticeEntity> page = baseMapper.selectPage(new Query<SystemnoticeEntity>(params).getPage(),wrapper);
        Page<SystemnoticeView> pageVo = (Page<SystemnoticeView>)page.convert(SystemnoticeView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<SystemnoticeVO> selectListVO(QueryWrapper<SystemnoticeEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public SystemnoticeVO selectVO(QueryWrapper<SystemnoticeEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<SystemnoticeView> selectListView(QueryWrapper<SystemnoticeEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public SystemnoticeView selectView(QueryWrapper<SystemnoticeEntity> wrapper) {
        SystemnoticeEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new SystemnoticeView(entity);
        } else {
            return null;
        }
	}


}

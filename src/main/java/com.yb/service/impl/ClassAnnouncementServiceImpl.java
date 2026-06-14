package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ClassAnnouncementDao;
import com.yb.entity.ClassAnnouncementEntity;
import com.yb.service.ClassAnnouncementService;
import com.yb.entity.vo.ClassAnnouncementVO;
import com.yb.entity.view.ClassAnnouncementView;

@Service("banjigonggaoService")
public class ClassAnnouncementServiceImpl extends ServiceImpl<ClassAnnouncementDao, ClassAnnouncementEntity> implements ClassAnnouncementService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ClassAnnouncementEntity> page = baseMapper.selectPage(new Query<ClassAnnouncementEntity>(params).getPage(),new QueryWrapper<ClassAnnouncementEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ClassAnnouncementEntity> wrapper) {
        Page<ClassAnnouncementEntity> page = baseMapper.selectPage(new Query<ClassAnnouncementEntity>(params).getPage(),wrapper);
        Page<ClassAnnouncementView> pageVo = (Page<ClassAnnouncementView>)page.convert(ClassAnnouncementView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ClassAnnouncementVO> selectListVO(QueryWrapper<ClassAnnouncementEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ClassAnnouncementVO selectVO(QueryWrapper<ClassAnnouncementEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ClassAnnouncementView> selectListView(QueryWrapper<ClassAnnouncementEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ClassAnnouncementView selectView(QueryWrapper<ClassAnnouncementEntity> wrapper) {
        ClassAnnouncementEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ClassAnnouncementView(entity);
        } else {
            return null;
        }
	}


}

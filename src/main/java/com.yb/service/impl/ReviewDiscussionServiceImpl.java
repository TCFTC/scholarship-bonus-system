package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ReviewDiscussionDao;
import com.yb.entity.ReviewDiscussionEntity;
import com.yb.service.ReviewDiscussionService;
import com.yb.entity.vo.ReviewDiscussionVO;
import com.yb.entity.view.ReviewDiscussionView;

@Service("discusspingyitoupiaoService")
public class ReviewDiscussionServiceImpl extends ServiceImpl<ReviewDiscussionDao, ReviewDiscussionEntity> implements ReviewDiscussionService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ReviewDiscussionEntity> page = baseMapper.selectPage(new Query<ReviewDiscussionEntity>(params).getPage(),new QueryWrapper<ReviewDiscussionEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ReviewDiscussionEntity> wrapper) {
        Page<ReviewDiscussionEntity> page = baseMapper.selectPage(new Query<ReviewDiscussionEntity>(params).getPage(),wrapper);
        Page<ReviewDiscussionView> pageVo = (Page<ReviewDiscussionView>)page.convert(ReviewDiscussionView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ReviewDiscussionVO> selectListVO(QueryWrapper<ReviewDiscussionEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ReviewDiscussionVO selectVO(QueryWrapper<ReviewDiscussionEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ReviewDiscussionView> selectListView(QueryWrapper<ReviewDiscussionEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ReviewDiscussionView selectView(QueryWrapper<ReviewDiscussionEntity> wrapper) {
        ReviewDiscussionEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ReviewDiscussionView(entity);
        } else {
            return null;
        }
	}


}

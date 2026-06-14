package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ReviewVoteDao;
import com.yb.entity.ReviewVoteEntity;
import com.yb.service.ReviewVoteService;
import com.yb.entity.vo.ReviewVoteVO;
import com.yb.entity.view.ReviewVoteView;

@Service("pingyitoupiaoService")
public class ReviewVoteServiceImpl extends ServiceImpl<ReviewVoteDao, ReviewVoteEntity> implements ReviewVoteService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ReviewVoteEntity> page = baseMapper.selectPage(new Query<ReviewVoteEntity>(params).getPage(),new QueryWrapper<ReviewVoteEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ReviewVoteEntity> wrapper) {
        Page<ReviewVoteEntity> page = baseMapper.selectPage(new Query<ReviewVoteEntity>(params).getPage(),wrapper);
        Page<ReviewVoteView> pageVo = (Page<ReviewVoteView>)page.convert(ReviewVoteView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ReviewVoteVO> selectListVO(QueryWrapper<ReviewVoteEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ReviewVoteVO selectVO(QueryWrapper<ReviewVoteEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ReviewVoteView> selectListView(QueryWrapper<ReviewVoteEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ReviewVoteView selectView(QueryWrapper<ReviewVoteEntity> wrapper) {
        ReviewVoteEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ReviewVoteView(entity);
        } else {
            return null;
        }
	}


}

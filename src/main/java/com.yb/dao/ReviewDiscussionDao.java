package com.yb.dao;

import com.yb.entity.ReviewDiscussionEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ReviewDiscussionVO;
import com.yb.entity.view.ReviewDiscussionView;


/**
 * 评论
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ReviewDiscussionDao extends BaseMapper<ReviewDiscussionEntity> {
	
	List<ReviewDiscussionVO> selectListVO(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);
	
	ReviewDiscussionVO selectVO(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);
	
	List<ReviewDiscussionView> selectListView(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);

	List<ReviewDiscussionView> selectListView(Page page,@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);

	
	ReviewDiscussionView selectView(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);
	

}

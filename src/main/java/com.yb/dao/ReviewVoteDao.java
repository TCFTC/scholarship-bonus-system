package com.yb.dao;

import com.yb.entity.ReviewVoteEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ReviewVoteVO;
import com.yb.entity.view.ReviewVoteView;


/**
 * 评议投票
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ReviewVoteDao extends BaseMapper<ReviewVoteEntity> {
	
	List<ReviewVoteVO> selectListVO(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);
	
	ReviewVoteVO selectVO(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);
	
	List<ReviewVoteView> selectListView(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);

	List<ReviewVoteView> selectListView(Page page,@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);

	
	ReviewVoteView selectView(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);
	

}

package com.yb.dao;

import com.yb.entity.ComprehensiveRankingEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ComprehensiveRankingVO;
import com.yb.entity.view.ComprehensiveRankingView;


/**
 * 综合排名
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ComprehensiveRankingDao extends BaseMapper<ComprehensiveRankingEntity> {
	
	List<ComprehensiveRankingVO> selectListVO(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);
	
	ComprehensiveRankingVO selectVO(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);
	
	List<ComprehensiveRankingView> selectListView(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);

	List<ComprehensiveRankingView> selectListView(Page page,@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);

	
	ComprehensiveRankingView selectView(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);
	

}

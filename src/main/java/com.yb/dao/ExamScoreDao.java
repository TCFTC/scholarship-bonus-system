package com.yb.dao;

import com.yb.entity.ExamScoreEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ExamScoreVO;
import com.yb.entity.view.ExamScoreView;


/**
 * 考试成绩
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ExamScoreDao extends BaseMapper<ExamScoreEntity> {
	
	List<ExamScoreVO> selectListVO(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);
	
	ExamScoreVO selectVO(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);
	
	List<ExamScoreView> selectListView(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);

	List<ExamScoreView> selectListView(Page page,@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);

	
	ExamScoreView selectView(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);
	

}

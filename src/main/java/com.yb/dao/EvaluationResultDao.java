package com.yb.dao;

import com.yb.entity.EvaluationResultEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.EvaluationResultVO;
import com.yb.entity.view.EvaluationResultView;


/**
 * 评定结果
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface EvaluationResultDao extends BaseMapper<EvaluationResultEntity> {
	
	List<EvaluationResultVO> selectListVO(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);
	
	EvaluationResultVO selectVO(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);
	
	List<EvaluationResultView> selectListView(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);

	List<EvaluationResultView> selectListView(Page page,@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);

	
	EvaluationResultView selectView(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);
	

}

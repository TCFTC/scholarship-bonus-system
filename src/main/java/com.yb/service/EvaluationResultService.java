package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.EvaluationResultEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.EvaluationResultVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.EvaluationResultView;


/**
 * 评定结果
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface EvaluationResultService extends IService<EvaluationResultEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<EvaluationResultVO> selectListVO(QueryWrapper<EvaluationResultEntity> wrapper);
   	
   	EvaluationResultVO selectVO(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);
   	
   	List<EvaluationResultView> selectListView(QueryWrapper<EvaluationResultEntity> wrapper);
   	
   	EvaluationResultView selectView(@Param("ew") QueryWrapper<EvaluationResultEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<EvaluationResultEntity> wrapper);

   	

}


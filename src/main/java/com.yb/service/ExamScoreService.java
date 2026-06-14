package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ExamScoreEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ExamScoreVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ExamScoreView;


/**
 * 考试成绩
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ExamScoreService extends IService<ExamScoreEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ExamScoreVO> selectListVO(QueryWrapper<ExamScoreEntity> wrapper);
   	
   	ExamScoreVO selectVO(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);
   	
   	List<ExamScoreView> selectListView(QueryWrapper<ExamScoreEntity> wrapper);
   	
   	ExamScoreView selectView(@Param("ew") QueryWrapper<ExamScoreEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ExamScoreEntity> wrapper);

   	

}


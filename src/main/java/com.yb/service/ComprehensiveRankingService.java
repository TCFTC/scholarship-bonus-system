package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ComprehensiveRankingEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ComprehensiveRankingVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ComprehensiveRankingView;


/**
 * 综合排名
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ComprehensiveRankingService extends IService<ComprehensiveRankingEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ComprehensiveRankingVO> selectListVO(QueryWrapper<ComprehensiveRankingEntity> wrapper);
   	
   	ComprehensiveRankingVO selectVO(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);
   	
   	List<ComprehensiveRankingView> selectListView(QueryWrapper<ComprehensiveRankingEntity> wrapper);
   	
   	ComprehensiveRankingView selectView(@Param("ew") QueryWrapper<ComprehensiveRankingEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ComprehensiveRankingEntity> wrapper);

   	

}


package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ReviewVoteEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ReviewVoteVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ReviewVoteView;


/**
 * 评议投票
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ReviewVoteService extends IService<ReviewVoteEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ReviewVoteVO> selectListVO(QueryWrapper<ReviewVoteEntity> wrapper);
   	
   	ReviewVoteVO selectVO(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);
   	
   	List<ReviewVoteView> selectListView(QueryWrapper<ReviewVoteEntity> wrapper);
   	
   	ReviewVoteView selectView(@Param("ew") QueryWrapper<ReviewVoteEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ReviewVoteEntity> wrapper);

   	

}


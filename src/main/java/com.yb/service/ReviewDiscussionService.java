package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ReviewDiscussionEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ReviewDiscussionVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ReviewDiscussionView;


/**
 * 评论
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ReviewDiscussionService extends IService<ReviewDiscussionEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ReviewDiscussionVO> selectListVO(QueryWrapper<ReviewDiscussionEntity> wrapper);
   	
   	ReviewDiscussionVO selectVO(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);
   	
   	List<ReviewDiscussionView> selectListView(QueryWrapper<ReviewDiscussionEntity> wrapper);
   	
   	ReviewDiscussionView selectView(@Param("ew") QueryWrapper<ReviewDiscussionEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ReviewDiscussionEntity> wrapper);

   	

}


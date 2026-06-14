package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ObjectionProcessEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ObjectionProcessVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ObjectionProcessView;


/**
 * 异议处理
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ObjectionProcessService extends IService<ObjectionProcessEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ObjectionProcessVO> selectListVO(QueryWrapper<ObjectionProcessEntity> wrapper);
   	
   	ObjectionProcessVO selectVO(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);
   	
   	List<ObjectionProcessView> selectListView(QueryWrapper<ObjectionProcessEntity> wrapper);
   	
   	ObjectionProcessView selectView(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ObjectionProcessEntity> wrapper);

   	

}


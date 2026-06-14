package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ObjectionInfoEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ObjectionInfoVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ObjectionInfoView;


/**
 * 异议信息
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ObjectionInfoService extends IService<ObjectionInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ObjectionInfoVO> selectListVO(QueryWrapper<ObjectionInfoEntity> wrapper);
   	
   	ObjectionInfoVO selectVO(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);
   	
   	List<ObjectionInfoView> selectListView(QueryWrapper<ObjectionInfoEntity> wrapper);
   	
   	ObjectionInfoView selectView(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ObjectionInfoEntity> wrapper);

   	

}


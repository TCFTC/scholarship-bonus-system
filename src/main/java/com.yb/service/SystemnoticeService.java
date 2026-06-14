package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.SystemnoticeEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.SystemnoticeVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.SystemnoticeView;


/**
 * 系统公告
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface SystemnoticeService extends IService<SystemnoticeEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<SystemnoticeVO> selectListVO(QueryWrapper<SystemnoticeEntity> wrapper);
   	
   	SystemnoticeVO selectVO(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);
   	
   	List<SystemnoticeView> selectListView(QueryWrapper<SystemnoticeEntity> wrapper);
   	
   	SystemnoticeView selectView(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<SystemnoticeEntity> wrapper);

   	

}


package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ApplicationInfoEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ApplicationInfoVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ApplicationInfoView;


/**
 * 申请信息
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ApplicationInfoService extends IService<ApplicationInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ApplicationInfoVO> selectListVO(QueryWrapper<ApplicationInfoEntity> wrapper);
   	
   	ApplicationInfoVO selectVO(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);
   	
   	List<ApplicationInfoView> selectListView(QueryWrapper<ApplicationInfoEntity> wrapper);
   	
   	ApplicationInfoView selectView(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ApplicationInfoEntity> wrapper);

   	

    List<Map<String, Object>> selectValue(Map<String, Object> params,QueryWrapper<ApplicationInfoEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params,QueryWrapper<ApplicationInfoEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params,QueryWrapper<ApplicationInfoEntity> wrapper);



}


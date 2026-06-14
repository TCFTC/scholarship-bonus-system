package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.DepartmentInfoEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.DepartmentInfoVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.DepartmentInfoView;


/**
 * 院系信息
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface DepartmentInfoService extends IService<DepartmentInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<DepartmentInfoVO> selectListVO(QueryWrapper<DepartmentInfoEntity> wrapper);
   	
   	DepartmentInfoVO selectVO(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);
   	
   	List<DepartmentInfoView> selectListView(QueryWrapper<DepartmentInfoEntity> wrapper);
   	
   	DepartmentInfoView selectView(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<DepartmentInfoEntity> wrapper);

   	

}


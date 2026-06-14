package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.SchoolClassEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.SchoolClassVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.SchoolClassView;


/**
 * 班级
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface SchoolClassService extends IService<SchoolClassEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<SchoolClassVO> selectListVO(QueryWrapper<SchoolClassEntity> wrapper);
   	
   	SchoolClassVO selectVO(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);
   	
   	List<SchoolClassView> selectListView(QueryWrapper<SchoolClassEntity> wrapper);
   	
   	SchoolClassView selectView(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<SchoolClassEntity> wrapper);

   	

}


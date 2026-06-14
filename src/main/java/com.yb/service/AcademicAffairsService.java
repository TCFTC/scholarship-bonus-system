package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.AcademicAffairsEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.AcademicAffairsVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.AcademicAffairsView;


/**
 * 教务
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface AcademicAffairsService extends IService<AcademicAffairsEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<AcademicAffairsVO> selectListVO(QueryWrapper<AcademicAffairsEntity> wrapper);
   	
   	AcademicAffairsVO selectVO(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);
   	
   	List<AcademicAffairsView> selectListView(QueryWrapper<AcademicAffairsEntity> wrapper);
   	
   	AcademicAffairsView selectView(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<AcademicAffairsEntity> wrapper);

   	

}


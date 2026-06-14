package com.yb.dao;

import com.yb.entity.AcademicAffairsEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.AcademicAffairsVO;
import com.yb.entity.view.AcademicAffairsView;


/**
 * 教务
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface AcademicAffairsDao extends BaseMapper<AcademicAffairsEntity> {
	
	List<AcademicAffairsVO> selectListVO(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);
	
	AcademicAffairsVO selectVO(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);
	
	List<AcademicAffairsView> selectListView(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);

	List<AcademicAffairsView> selectListView(Page page,@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);

	
	AcademicAffairsView selectView(@Param("ew") QueryWrapper<AcademicAffairsEntity> wrapper);
	

}

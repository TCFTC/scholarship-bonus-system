package com.yb.dao;

import com.yb.entity.SchoolClassEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.SchoolClassVO;
import com.yb.entity.view.SchoolClassView;


/**
 * 班级
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface SchoolClassDao extends BaseMapper<SchoolClassEntity> {
	
	List<SchoolClassVO> selectListVO(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);
	
	SchoolClassVO selectVO(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);
	
	List<SchoolClassView> selectListView(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);

	List<SchoolClassView> selectListView(Page page,@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);

	
	SchoolClassView selectView(@Param("ew") QueryWrapper<SchoolClassEntity> wrapper);
	

}

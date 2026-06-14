package com.yb.dao;

import com.yb.entity.DepartmentInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.DepartmentInfoVO;
import com.yb.entity.view.DepartmentInfoView;


/**
 * 院系信息
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface DepartmentInfoDao extends BaseMapper<DepartmentInfoEntity> {
	
	List<DepartmentInfoVO> selectListVO(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);
	
	DepartmentInfoVO selectVO(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);
	
	List<DepartmentInfoView> selectListView(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);

	List<DepartmentInfoView> selectListView(Page page,@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);

	
	DepartmentInfoView selectView(@Param("ew") QueryWrapper<DepartmentInfoEntity> wrapper);
	

}

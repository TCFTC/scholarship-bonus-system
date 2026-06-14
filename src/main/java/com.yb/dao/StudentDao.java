package com.yb.dao;

import com.yb.entity.StudentEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.StudentVO;
import com.yb.entity.view.StudentView;


/**
 * 学生
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface StudentDao extends BaseMapper<StudentEntity> {
	
	List<StudentVO> selectListVO(@Param("ew") QueryWrapper<StudentEntity> wrapper);
	
	StudentVO selectVO(@Param("ew") QueryWrapper<StudentEntity> wrapper);
	
	List<StudentView> selectListView(@Param("ew") QueryWrapper<StudentEntity> wrapper);

	List<StudentView> selectListView(Page page,@Param("ew") QueryWrapper<StudentEntity> wrapper);

	
	StudentView selectView(@Param("ew") QueryWrapper<StudentEntity> wrapper);
	

}

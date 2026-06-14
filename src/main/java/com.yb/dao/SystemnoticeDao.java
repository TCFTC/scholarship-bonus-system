package com.yb.dao;

import com.yb.entity.SystemnoticeEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.SystemnoticeVO;
import com.yb.entity.view.SystemnoticeView;


/**
 * 系统公告
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface SystemnoticeDao extends BaseMapper<SystemnoticeEntity> {
	
	List<SystemnoticeVO> selectListVO(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);
	
	SystemnoticeVO selectVO(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);
	
	List<SystemnoticeView> selectListView(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);

	List<SystemnoticeView> selectListView(Page page,@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);

	
	SystemnoticeView selectView(@Param("ew") QueryWrapper<SystemnoticeEntity> wrapper);
	

}

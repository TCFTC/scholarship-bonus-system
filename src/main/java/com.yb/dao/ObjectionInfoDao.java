package com.yb.dao;

import com.yb.entity.ObjectionInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ObjectionInfoVO;
import com.yb.entity.view.ObjectionInfoView;


/**
 * 异议信息
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ObjectionInfoDao extends BaseMapper<ObjectionInfoEntity> {
	
	List<ObjectionInfoVO> selectListVO(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);
	
	ObjectionInfoVO selectVO(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);
	
	List<ObjectionInfoView> selectListView(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);

	List<ObjectionInfoView> selectListView(Page page,@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);

	
	ObjectionInfoView selectView(@Param("ew") QueryWrapper<ObjectionInfoEntity> wrapper);
	

}

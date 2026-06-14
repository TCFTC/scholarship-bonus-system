package com.yb.dao;

import com.yb.entity.ObjectionProcessEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ObjectionProcessVO;
import com.yb.entity.view.ObjectionProcessView;


/**
 * 异议处理
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ObjectionProcessDao extends BaseMapper<ObjectionProcessEntity> {
	
	List<ObjectionProcessVO> selectListVO(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);
	
	ObjectionProcessVO selectVO(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);
	
	List<ObjectionProcessView> selectListView(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);

	List<ObjectionProcessView> selectListView(Page page,@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);

	
	ObjectionProcessView selectView(@Param("ew") QueryWrapper<ObjectionProcessEntity> wrapper);
	

}

package com.yb.dao;

import com.yb.entity.ApplicationInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ApplicationInfoVO;
import com.yb.entity.view.ApplicationInfoView;


/**
 * 申请信息
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface ApplicationInfoDao extends BaseMapper<ApplicationInfoEntity> {
	
	List<ApplicationInfoVO> selectListVO(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);
	
	ApplicationInfoVO selectVO(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);
	
	List<ApplicationInfoView> selectListView(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);

	List<ApplicationInfoView> selectListView(Page page,@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);

	
	ApplicationInfoView selectView(@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);
	

    List<Map<String, Object>> selectValue(@Param("params") Map<String, Object> params,@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(@Param("params") Map<String, Object> params,@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);

    List<Map<String, Object>> selectGroup(@Param("params") Map<String, Object> params,@Param("ew") QueryWrapper<ApplicationInfoEntity> wrapper);



}

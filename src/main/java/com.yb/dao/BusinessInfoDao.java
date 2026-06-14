package com.yb.dao;

import com.yb.entity.BusinessInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.BusinessInfoVO;
import com.yb.entity.view.BusinessInfoView;


/**
 * 业务信息
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface BusinessInfoDao extends BaseMapper<BusinessInfoEntity> {
	
	List<BusinessInfoVO> selectListVO(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);
	
	BusinessInfoVO selectVO(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);
	
	List<BusinessInfoView> selectListView(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);

	List<BusinessInfoView> selectListView(Page page,@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);

	
	BusinessInfoView selectView(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);
	

}

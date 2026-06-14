package com.yb.dao;

import com.yb.entity.CounselorEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.CounselorVO;
import com.yb.entity.view.CounselorView;


/**
 * 辅导员
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface CounselorDao extends BaseMapper<CounselorEntity> {
	
	List<CounselorVO> selectListVO(@Param("ew") QueryWrapper<CounselorEntity> wrapper);
	
	CounselorVO selectVO(@Param("ew") QueryWrapper<CounselorEntity> wrapper);
	
	List<CounselorView> selectListView(@Param("ew") QueryWrapper<CounselorEntity> wrapper);

	List<CounselorView> selectListView(Page page,@Param("ew") QueryWrapper<CounselorEntity> wrapper);

	
	CounselorView selectView(@Param("ew") QueryWrapper<CounselorEntity> wrapper);
	

}

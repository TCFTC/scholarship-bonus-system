package com.yb.dao;

import com.yb.entity.ClassAnnouncementEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ClassAnnouncementVO;
import com.yb.entity.view.ClassAnnouncementView;


/**
 * 班级公告
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ClassAnnouncementDao extends BaseMapper<ClassAnnouncementEntity> {
	
	List<ClassAnnouncementVO> selectListVO(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);
	
	ClassAnnouncementVO selectVO(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);
	
	List<ClassAnnouncementView> selectListView(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);

	List<ClassAnnouncementView> selectListView(Page page,@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);

	
	ClassAnnouncementView selectView(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);
	

}

package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ClassAnnouncementEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ClassAnnouncementVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ClassAnnouncementView;


/**
 * 班级公告
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface ClassAnnouncementService extends IService<ClassAnnouncementEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<ClassAnnouncementVO> selectListVO(QueryWrapper<ClassAnnouncementEntity> wrapper);
   	
   	ClassAnnouncementVO selectVO(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);
   	
   	List<ClassAnnouncementView> selectListView(QueryWrapper<ClassAnnouncementEntity> wrapper);
   	
   	ClassAnnouncementView selectView(@Param("ew") QueryWrapper<ClassAnnouncementEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<ClassAnnouncementEntity> wrapper);

   	

}


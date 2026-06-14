package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.CounselorEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.CounselorVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.CounselorView;


/**
 * 辅导员
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface CounselorService extends IService<CounselorEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<CounselorVO> selectListVO(QueryWrapper<CounselorEntity> wrapper);
   	
   	CounselorVO selectVO(@Param("ew") QueryWrapper<CounselorEntity> wrapper);
   	
   	List<CounselorView> selectListView(QueryWrapper<CounselorEntity> wrapper);
   	
   	CounselorView selectView(@Param("ew") QueryWrapper<CounselorEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<CounselorEntity> wrapper);

   	

}


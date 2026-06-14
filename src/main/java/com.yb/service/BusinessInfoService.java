package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.BusinessInfoEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.BusinessInfoVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.BusinessInfoView;


/**
 * 业务信息
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface BusinessInfoService extends IService<BusinessInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<BusinessInfoVO> selectListVO(QueryWrapper<BusinessInfoEntity> wrapper);
   	
   	BusinessInfoVO selectVO(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);
   	
   	List<BusinessInfoView> selectListView(QueryWrapper<BusinessInfoEntity> wrapper);
   	
   	BusinessInfoView selectView(@Param("ew") QueryWrapper<BusinessInfoEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<BusinessInfoEntity> wrapper);

   	

}


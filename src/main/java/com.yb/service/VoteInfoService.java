package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.VoteInfoEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.VoteInfoVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.VoteInfoView;


/**
 * 投票信息
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface VoteInfoService extends IService<VoteInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<VoteInfoVO> selectListVO(QueryWrapper<VoteInfoEntity> wrapper);
   	
   	VoteInfoVO selectVO(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);
   	
   	List<VoteInfoView> selectListView(QueryWrapper<VoteInfoEntity> wrapper);
   	
   	VoteInfoView selectView(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<VoteInfoEntity> wrapper);

   	

}


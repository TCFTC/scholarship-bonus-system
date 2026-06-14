package com.yb.dao;

import com.yb.entity.VoteInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.VoteInfoVO;
import com.yb.entity.view.VoteInfoView;


/**
 * 投票信息
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
public interface VoteInfoDao extends BaseMapper<VoteInfoEntity> {
	
	List<VoteInfoVO> selectListVO(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);
	
	VoteInfoVO selectVO(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);
	
	List<VoteInfoView> selectListView(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);

	List<VoteInfoView> selectListView(Page page,@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);

	
	VoteInfoView selectView(@Param("ew") QueryWrapper<VoteInfoEntity> wrapper);
	

}

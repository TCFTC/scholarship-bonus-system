package com.yb.dao;

import com.yb.entity.ObjectionChatEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.ObjectionChatVO;
import com.yb.entity.view.ObjectionChatView;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ObjectionChatDao extends BaseMapper<ObjectionChatEntity> {
    List<ObjectionChatVO> selectListVO(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    ObjectionChatVO selectVO(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    List<ObjectionChatView> selectListView(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    List<ObjectionChatView> selectListView(Page page, @Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    ObjectionChatView selectView(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
}

package com.yb.dao;

import com.yb.entity.SmartScreeningEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.SmartScreeningVO;
import com.yb.entity.view.SmartScreeningView;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SmartScreeningDao extends BaseMapper<SmartScreeningEntity> {
    List<SmartScreeningVO> selectListVO(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    SmartScreeningVO selectVO(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    List<SmartScreeningView> selectListView(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    List<SmartScreeningView> selectListView(Page page, @Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    SmartScreeningView selectView(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
}

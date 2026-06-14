package com.yb.dao;

import com.yb.entity.BonusDistributionEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.BonusDistributionVO;
import com.yb.entity.view.BonusDistributionView;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BonusDistributionDao extends BaseMapper<BonusDistributionEntity> {

    List<BonusDistributionVO> selectListVO(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    BonusDistributionVO selectVO(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    List<BonusDistributionView> selectListView(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    List<BonusDistributionView> selectListView(Page page, @Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    BonusDistributionView selectView(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);
}

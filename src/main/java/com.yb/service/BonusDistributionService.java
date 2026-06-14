package com.yb.service;

import com.yb.entity.BonusDistributionEntity;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.BonusDistributionVO;
import com.yb.entity.view.BonusDistributionView;
import org.apache.ibatis.annotations.Param;

public interface BonusDistributionService extends IService<BonusDistributionEntity> {

    PageUtils queryPage(Map<String, Object> params);

    List<BonusDistributionVO> selectListVO(QueryWrapper<BonusDistributionEntity> wrapper);

    BonusDistributionVO selectVO(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    List<BonusDistributionView> selectListView(QueryWrapper<BonusDistributionEntity> wrapper);

    BonusDistributionView selectView(@Param("ew") QueryWrapper<BonusDistributionEntity> wrapper);

    PageUtils queryPage(Map<String, Object> params, QueryWrapper<BonusDistributionEntity> wrapper);
}

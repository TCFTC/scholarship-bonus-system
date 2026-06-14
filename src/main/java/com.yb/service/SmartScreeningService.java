package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.SmartScreeningEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.SmartScreeningVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.SmartScreeningView;

public interface SmartScreeningService extends IService<SmartScreeningEntity> {
    PageUtils queryPage(Map<String, Object> params);
    List<SmartScreeningVO> selectListVO(QueryWrapper<SmartScreeningEntity> wrapper);
    SmartScreeningVO selectVO(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    List<SmartScreeningView> selectListView(QueryWrapper<SmartScreeningEntity> wrapper);
    SmartScreeningView selectView(@Param("ew") QueryWrapper<SmartScreeningEntity> wrapper);
    PageUtils queryPage(Map<String, Object> params, QueryWrapper<SmartScreeningEntity> wrapper);
}

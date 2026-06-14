package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.DisciplinaryRecordEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.DisciplinaryRecordVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.DisciplinaryRecordView;

public interface DisciplinaryRecordService extends IService<DisciplinaryRecordEntity> {
    PageUtils queryPage(Map<String, Object> params);
    List<DisciplinaryRecordVO> selectListVO(QueryWrapper<DisciplinaryRecordEntity> wrapper);
    DisciplinaryRecordVO selectVO(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    List<DisciplinaryRecordView> selectListView(QueryWrapper<DisciplinaryRecordEntity> wrapper);
    DisciplinaryRecordView selectView(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    PageUtils queryPage(Map<String, Object> params, QueryWrapper<DisciplinaryRecordEntity> wrapper);
}

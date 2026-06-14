package com.yb.dao;

import com.yb.entity.DisciplinaryRecordEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.DisciplinaryRecordVO;
import com.yb.entity.view.DisciplinaryRecordView;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DisciplinaryRecordDao extends BaseMapper<DisciplinaryRecordEntity> {
    List<DisciplinaryRecordVO> selectListVO(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    DisciplinaryRecordVO selectVO(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    List<DisciplinaryRecordView> selectListView(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    List<DisciplinaryRecordView> selectListView(Page page, @Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
    DisciplinaryRecordView selectView(@Param("ew") QueryWrapper<DisciplinaryRecordEntity> wrapper);
}

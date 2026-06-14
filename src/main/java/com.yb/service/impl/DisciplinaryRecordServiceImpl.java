package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.dao.DisciplinaryRecordDao;
import com.yb.entity.DisciplinaryRecordEntity;
import com.yb.service.DisciplinaryRecordService;
import com.yb.entity.vo.DisciplinaryRecordVO;
import com.yb.entity.view.DisciplinaryRecordView;

@Service("disciplinaryRecordService")
public class DisciplinaryRecordServiceImpl extends ServiceImpl<DisciplinaryRecordDao, DisciplinaryRecordEntity> implements DisciplinaryRecordService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<DisciplinaryRecordEntity> page = baseMapper.selectPage(new Query<DisciplinaryRecordEntity>(params).getPage(), new QueryWrapper<>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<DisciplinaryRecordEntity> wrapper) {
        Page<DisciplinaryRecordEntity> page = baseMapper.selectPage(new Query<DisciplinaryRecordEntity>(params).getPage(), wrapper);
        Page<DisciplinaryRecordView> pageVo = (Page<DisciplinaryRecordView>) page.convert(DisciplinaryRecordView::new);
        return new PageUtils(pageVo);
    }

    @Override
    public List<DisciplinaryRecordVO> selectListVO(QueryWrapper<DisciplinaryRecordEntity> wrapper) {
        return baseMapper.selectListVO(wrapper);
    }

    @Override
    public DisciplinaryRecordVO selectVO(QueryWrapper<DisciplinaryRecordEntity> wrapper) {
        return baseMapper.selectVO(wrapper);
    }

    @Override
    public List<DisciplinaryRecordView> selectListView(QueryWrapper<DisciplinaryRecordEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public DisciplinaryRecordView selectView(QueryWrapper<DisciplinaryRecordEntity> wrapper) {
        DisciplinaryRecordEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) return new DisciplinaryRecordView(entity);
        return null;
    }
}

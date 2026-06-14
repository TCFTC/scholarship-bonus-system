package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.dao.CertificateMaterialDao;
import com.yb.entity.CertificateMaterialEntity;
import com.yb.service.CertificateMaterialService;
import com.yb.entity.vo.CertificateMaterialVO;
import com.yb.entity.view.CertificateMaterialView;

@Service("certificateMaterialService")
public class CertificateMaterialServiceImpl extends ServiceImpl<CertificateMaterialDao, CertificateMaterialEntity> implements CertificateMaterialService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<CertificateMaterialEntity> page = baseMapper.selectPage(new Query<CertificateMaterialEntity>(params).getPage(), new QueryWrapper<>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<CertificateMaterialEntity> wrapper) {
        Page<CertificateMaterialEntity> page = baseMapper.selectPage(new Query<CertificateMaterialEntity>(params).getPage(), wrapper);
        Page<CertificateMaterialView> pageVo = (Page<CertificateMaterialView>) page.convert(CertificateMaterialView::new);
        return new PageUtils(pageVo);
    }

    @Override
    public List<CertificateMaterialVO> selectListVO(QueryWrapper<CertificateMaterialEntity> wrapper) {
        return baseMapper.selectListVO(wrapper);
    }

    @Override
    public CertificateMaterialVO selectVO(QueryWrapper<CertificateMaterialEntity> wrapper) {
        return baseMapper.selectVO(wrapper);
    }

    @Override
    public List<CertificateMaterialView> selectListView(QueryWrapper<CertificateMaterialEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public CertificateMaterialView selectView(QueryWrapper<CertificateMaterialEntity> wrapper) {
        CertificateMaterialEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) return new CertificateMaterialView(entity);
        return null;
    }
}

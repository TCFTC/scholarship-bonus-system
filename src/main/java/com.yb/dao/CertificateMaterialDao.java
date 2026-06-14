package com.yb.dao;

import com.yb.entity.CertificateMaterialEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.CertificateMaterialVO;
import com.yb.entity.view.CertificateMaterialView;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CertificateMaterialDao extends BaseMapper<CertificateMaterialEntity> {
    List<CertificateMaterialVO> selectListVO(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    CertificateMaterialVO selectVO(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    List<CertificateMaterialView> selectListView(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    List<CertificateMaterialView> selectListView(Page page, @Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    CertificateMaterialView selectView(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
}

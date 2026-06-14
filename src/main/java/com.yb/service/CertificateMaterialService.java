package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.CertificateMaterialEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.CertificateMaterialVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.CertificateMaterialView;

public interface CertificateMaterialService extends IService<CertificateMaterialEntity> {
    PageUtils queryPage(Map<String, Object> params);
    List<CertificateMaterialVO> selectListVO(QueryWrapper<CertificateMaterialEntity> wrapper);
    CertificateMaterialVO selectVO(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    List<CertificateMaterialView> selectListView(QueryWrapper<CertificateMaterialEntity> wrapper);
    CertificateMaterialView selectView(@Param("ew") QueryWrapper<CertificateMaterialEntity> wrapper);
    PageUtils queryPage(Map<String, Object> params, QueryWrapper<CertificateMaterialEntity> wrapper);
}

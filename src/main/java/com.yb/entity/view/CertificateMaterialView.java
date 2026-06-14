package com.yb.entity.view;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yb.entity.CertificateMaterialEntity;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;

@TableName("certificate_material")
public class CertificateMaterialView extends CertificateMaterialEntity implements Serializable {
    public CertificateMaterialView() {}
    public CertificateMaterialView(CertificateMaterialEntity entity) {
        try { BeanUtils.copyProperties(entity, this); }
        catch (BeansException e) { e.printStackTrace(); }
    }
}

package com.yb.entity.view;

import com.yb.entity.DisciplinaryRecordEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.io.Serializable;

@TableName("disciplinary_record")
public class DisciplinaryRecordView extends DisciplinaryRecordEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public DisciplinaryRecordView() {}

    public DisciplinaryRecordView(DisciplinaryRecordEntity entity) {
        try { BeanUtils.copyProperties(entity, this); }
        catch (BeansException e) { e.printStackTrace(); }
    }
}

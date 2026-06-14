package com.yb.entity.view;

import com.yb.entity.SmartScreeningEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.io.Serializable;

@TableName("screening_result")
public class SmartScreeningView extends SmartScreeningEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public SmartScreeningView() {}

    public SmartScreeningView(SmartScreeningEntity entity) {
        try { BeanUtils.copyProperties(entity, this); }
        catch (BeansException e) { e.printStackTrace(); }
    }
}

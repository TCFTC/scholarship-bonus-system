package com.yb.entity.view;

import com.yb.entity.BonusDistributionEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.io.Serializable;

@TableName("bonus_distribution")
public class BonusDistributionView extends BonusDistributionEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public BonusDistributionView() {}

    public BonusDistributionView(BonusDistributionEntity entity) {
        try {
            BeanUtils.copyProperties(entity, this);
        } catch (BeansException e) {
            e.printStackTrace();
        }
    }
}

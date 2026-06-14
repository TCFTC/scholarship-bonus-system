package com.yb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.dao.PublicityPeriodDao;
import com.yb.entity.PublicityPeriodEntity;
import com.yb.service.PublicityPeriodService;
import org.springframework.stereotype.Service;

@Service("publicityPeriodService")
public class PublicityPeriodServiceImpl extends ServiceImpl<PublicityPeriodDao, PublicityPeriodEntity>
        implements PublicityPeriodService {
}

package com.yb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.dao.BusinessFilingDao;
import com.yb.entity.BusinessFilingEntity;
import com.yb.service.BusinessFilingService;
import org.springframework.stereotype.Service;

@Service("businessFilingService")
public class BusinessFilingServiceImpl extends ServiceImpl<BusinessFilingDao, BusinessFilingEntity>
        implements BusinessFilingService {
}

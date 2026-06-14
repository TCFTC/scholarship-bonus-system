package com.yb.service.impl;

import com.yb.dao.AuditLogDao;
import com.yb.entity.AuditLogEntity;
import com.yb.service.AuditLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AuditLogServiceImpl extends ServiceImpl<AuditLogDao, AuditLogEntity> implements AuditLogService {
}

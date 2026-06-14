package com.yb.dao;

import com.yb.entity.AuditLogEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogDao extends BaseMapper<AuditLogEntity> {
}

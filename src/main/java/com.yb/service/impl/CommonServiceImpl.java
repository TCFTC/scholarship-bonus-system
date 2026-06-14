package com.yb.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.yb.dao.CommonDao;
import com.yb.service.CommonService;

/**
 * 系统用户
 */
@Service("commonService")
public class CommonServiceImpl implements CommonService {

    @Autowired
    private CommonDao commonDao;

    @Override
    public List<String> getOption(Map<String, Object> params) {
        return commonDao.getOption(params);
    }

    @Override
    public Map<String, Object> getFollowByOption(Map<String, Object> params) {
        return commonDao.getFollowByOption(params);
    }

    @Override
    public void sh(Map<String, Object> params) {
        commonDao.sh(params);
    }

    @Override
    public int remindCount(Map<String, Object> params) {
        return commonDao.remindCount(params);
    }

    @Override
    public Map<String, Object> selectCal(Map<String, Object> params) {
        return commonDao.selectCal(params);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params) {
        return commonDao.selectGroup(params);
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params) {
        return commonDao.selectValue(params);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params) {
        return commonDao.selectTimeStatValue(params);
    }

    @Override
    public Boolean updateColumn(Map<String, Object> params) {
        return commonDao.updateColumn(params) > 0;
    }

    @Override
    public Boolean deleteColumn(Map<String, Object> params) {
        return commonDao.deleteColumn(params) > 0;
    }

    @Override
    public Boolean shBatch(Map<String, Object> params) {
        return commonDao.shBatch(params) > 0;
    }

    @Override
    public Boolean batchUpdateStatus(Map<String, Object> params) {
        return commonDao.batchUpdateStatus(params) > 0;
    }

    @Override
    public List<Map<String, Object>> selectAllForExport(Map<String, Object> params) {
        return commonDao.selectAllForExport(params);
    }

    @Override
    public List<Map<String, Object>> getTableColumns(Map<String, Object> params) {
        return commonDao.getTableColumns(params);
    }

    @Override
    public Boolean batchInsert(Map<String, Object> params) {
        return commonDao.batchInsert(params) > 0;
    }
}

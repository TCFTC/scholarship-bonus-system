package com.yb.service;

import java.util.List;
import java.util.Map;

public interface CommonService {
    List<String> getOption(Map<String, Object> params);

    Map<String, Object> getFollowByOption(Map<String, Object> params);

    void sh(Map<String, Object> params);

    int remindCount(Map<String, Object> params);

    Map<String, Object> selectCal(Map<String, Object> params);

    List<Map<String, Object>> selectGroup(Map<String, Object> params);

    List<Map<String, Object>> selectValue(Map<String, Object> params);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params);

    Boolean updateColumn(Map<String, Object> params);

    Boolean deleteColumn(Map<String, Object> params);

    /** 批量审核 */
    Boolean shBatch(Map<String, Object> params);

    /** 批量更新状态 */
    Boolean batchUpdateStatus(Map<String, Object> params);

    /** 导出查询 */
    List<Map<String, Object>> selectAllForExport(Map<String, Object> params);

    /** 获取表列信息 */
    List<Map<String, Object>> getTableColumns(Map<String, Object> params);

    /** 批量插入 */
    Boolean batchInsert(Map<String, Object> params);
}

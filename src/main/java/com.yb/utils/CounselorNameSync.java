package com.yb.utils;

import org.apache.commons.lang3.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.CounselorEntity;
import com.yb.service.CounselorService;

/**
 * 根据辅导员账号从 counselor 表同步辅导姓名，保证外键关联数据一致。
 */
public final class CounselorNameSync {

    private CounselorNameSync() {}

    public static String resolveCounselorName(CounselorService counselorService, String counselorAccount) {
        if (counselorService == null || StringUtils.isBlank(counselorAccount)) {
            return null;
        }
        CounselorEntity counselor = counselorService.getOne(
                new QueryWrapper<CounselorEntity>().eq("counselor_account", counselorAccount));
        return counselor != null ? counselor.getCounselorName() : null;
    }

    public static void applyToExamScore(CounselorService counselorService, com.yb.entity.ExamScoreEntity entity) {
        if (entity == null) {
            return;
        }
        String name = resolveCounselorName(counselorService, entity.getCounselorAccount());
        if (name != null) {
            entity.setCounselorName(name);
        }
    }

    public static void applyToComprehensiveRanking(
            CounselorService counselorService, com.yb.entity.ComprehensiveRankingEntity entity) {
        if (entity == null) {
            return;
        }
        String name = resolveCounselorName(counselorService, entity.getCounselorAccount());
        if (name != null) {
            entity.setCounselorName(name);
        }
    }
}

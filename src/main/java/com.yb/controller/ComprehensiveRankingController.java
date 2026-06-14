package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ComprehensiveRankingEntity;
import com.yb.entity.view.ComprehensiveRankingView;
import com.yb.service.ComprehensiveRankingService;
import com.yb.service.CounselorService;
import com.yb.utils.*;

@RestController
@RequestMapping("/comprehensiveRanking")
public class ComprehensiveRankingController extends BaseController<ComprehensiveRankingEntity, ComprehensiveRankingService> {

    @Autowired
    private ComprehensiveRankingService zonghepaimingService;
    @Autowired
    private CounselorService counselorService;
    @Autowired
    private com.yb.job.ComprehensiveRankingJobService comprehensiveRankingJobService;

    @Override
    protected String getTableName() {
        return "comprehensive_ranking";
    }

    /** 学生仅查本人学号；辅导员仅查所辖记录 */
    private void applyRoleScope(ComprehensiveRankingEntity entity, HttpServletRequest request) {
        String tableName = SessionUtil.getTableName(request);
        String username = SessionUtil.getUsername(request);
        if ("student".equals(tableName) && StringUtils.isNotBlank(username)) {
            entity.setStudentNo(username);
        } else if ("counselor".equals(tableName) && StringUtils.isNotBlank(username)) {
            entity.setCounselorAccount(username);
        }
    }

    /** 成绩排序：正序=成绩从高到低（第一名在前），逆序=成绩从低到高 */
    private void applyScoreSort(QueryWrapper<ComprehensiveRankingEntity> ew, String scoreSort) {
        if ("逆序".equals(scoreSort)) {
            ew.orderByAsc("score").orderByDesc("ranking");
        } else {
            ew.orderByDesc("score").orderByAsc("ranking");
        }
    }

    private PageUtils queryRankingPage(Map<String, Object> params, QueryWrapper<ComprehensiveRankingEntity> ew,
            String scoreSort) {
        String sortMode = StringUtils.isNotBlank(scoreSort) ? scoreSort : "正序";
        Map<String, Object> queryParams = new HashMap<>(params);
        queryParams.remove("sort");
        queryParams.remove("order");
        applyScoreSort(ew, sortMode);
        return zonghepaimingService.queryPage(queryParams,
                MPUtil.sort(MPUtil.between(ew, queryParams), queryParams));
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ComprehensiveRankingEntity zonghepaiming,
            @RequestParam(required = false) String scoreSort,
            HttpServletRequest request) {
        applyRoleScope(zonghepaiming, request);
        QueryWrapper<ComprehensiveRankingEntity> ew = new QueryWrapper<>();
        PageUtils page = queryRankingPage(params, MPUtil.likeOrEq(ew, zonghepaiming), scoreSort);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ComprehensiveRankingEntity zonghepaiming,
            @RequestParam(required = false) Double xuefenstart,
            @RequestParam(required = false) Double xuefenend,
            @RequestParam(required = false) Double chengjistart,
            @RequestParam(required = false) Double chengjiend,
            @RequestParam(required = false) String scoreSort,
            HttpServletRequest request) {
        QueryWrapper<ComprehensiveRankingEntity> ew = new QueryWrapper<>();
        if (xuefenstart != null) ew.ge("credit", xuefenstart);
        if (xuefenend != null) ew.le("credit", xuefenend);
        if (chengjistart != null) ew.ge("score", chengjistart);
        if (chengjiend != null) ew.le("score", chengjiend);

        applyRoleScope(zonghepaiming, request);

        PageUtils page = queryRankingPage(params, MPUtil.likeOrEq(ew, zonghepaiming), scoreSort);
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ComprehensiveRankingEntity zonghepaiming) {
        QueryWrapper<ComprehensiveRankingEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(zonghepaiming, "comprehensive_ranking"));
        return R.ok().put("data", zonghepaimingService.selectListView(ew));
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增综合排名")
    public R save(@RequestBody ComprehensiveRankingEntity zonghepaiming, HttpServletRequest request) {
        CounselorNameSync.applyToComprehensiveRanking(counselorService, zonghepaiming);
        zonghepaimingService.save(zonghepaiming);
        return R.ok();
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增综合排名")
    public R add(@RequestBody ComprehensiveRankingEntity zonghepaiming, HttpServletRequest request) {
        CounselorNameSync.applyToComprehensiveRanking(counselorService, zonghepaiming);
        zonghepaimingService.save(zonghepaiming);
        return R.ok();
    }

    @Override
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改综合排名")
    public R update(@RequestBody ComprehensiveRankingEntity zonghepaiming, HttpServletRequest request) {
        CounselorNameSync.applyToComprehensiveRanking(counselorService, zonghepaiming);
        zonghepaimingService.updateById(zonghepaiming);
        return R.ok();
    }

    @RequestMapping("/query")
    public R query(ComprehensiveRankingEntity zonghepaiming) {
        QueryWrapper<ComprehensiveRankingEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(zonghepaiming, "comprehensive_ranking"));
        ComprehensiveRankingView view = zonghepaimingService.selectView(ew);
        return R.ok("查询综合排名成功").put("data", view);
    }

    /**
     * 根据全部考试成绩重新生成综合排名
     */
    @RequestMapping("/generateRanking")
    @SysLog("生成综合排名")
    public R generateRanking() {
        Map<String, Object> summary = comprehensiveRankingJobService.runFullRanking();
        return R.ok("排名生成完成：共" + summary.get("studentCount") + "人，写入"
                        + summary.get("savedCount") + "条")
                .put("data", summary);
    }
}

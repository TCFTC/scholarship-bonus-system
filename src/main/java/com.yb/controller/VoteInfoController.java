package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ReviewVoteEntity;
import com.yb.entity.VoteInfoEntity;
import com.yb.entity.view.VoteInfoView;
import com.yb.service.ReviewVoteService;
import com.yb.service.VoteInfoService;
import com.yb.utils.*;

@RestController
@RequestMapping("/voteInfo")
public class VoteInfoController extends BaseController<VoteInfoEntity, VoteInfoService> {

    @Autowired
    private VoteInfoService toupiaoxinxiService;

    @Autowired
    private ReviewVoteService reviewVoteService;

    @Autowired
    private RelatedInfoEnricher relatedInfoEnricher;

    @Override
    protected String getTableName() {
        return "vote_info";
    }

    private void applyCrossFilters(QueryWrapper<VoteInfoEntity> ew, Map<String, Object> params) {
        if (params.containsKey("crossrefid")) {
            ew.eq("cross_ref_id", params.get("crossrefid"));
            params.remove("crossrefid");
        }
        if (params.containsKey("crossRefId")) {
            ew.eq("cross_ref_id", params.get("crossRefId"));
            params.remove("crossRefId");
        }
        if (params.containsKey("crossuserid")) {
            ew.eq("cross_user_id", params.get("crossuserid"));
            params.remove("crossuserid");
        }
        if (params.containsKey("crossUserId")) {
            ew.eq("cross_user_id", params.get("crossUserId"));
            params.remove("crossUserId");
        }
    }

    private R rejectDuplicateVote(VoteInfoEntity entity) {
        if (entity.getCrossRefId() == null || entity.getCrossUserId() == null) {
            return R.error("投票参数不完整，请从评议投票列表重新操作");
        }
        long count = toupiaoxinxiService.count(new QueryWrapper<VoteInfoEntity>()
                .eq("cross_ref_id", entity.getCrossRefId())
                .eq("cross_user_id", entity.getCrossUserId()));
        if (count > 0) {
            return R.error("您已投过票，不能重复投票");
        }
        return null;
    }

    private void prepareVoteEntity(VoteInfoEntity entity, HttpServletRequest request) {
        if (entity.getCrossUserId() == null || entity.getCrossUserId() <= 0) {
            Object sessionUserId = request.getSession().getAttribute("userId");
            if (sessionUserId != null) {
                entity.setCrossUserId(Long.valueOf(sessionUserId.toString()));
            }
        }
        if (entity.getVoteCount() == null || entity.getVoteCount() <= 0) {
            entity.setVoteCount(1);
        }
        if (entity.getVoteTime() == null) {
            entity.setVoteTime(new Date());
        }
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
        relatedInfoEnricher.applyOnSave(entity);
    }

    private void syncReviewVoteCount(Long crossRefId, int delta) {
        if (crossRefId == null || delta == 0) {
            return;
        }
        ReviewVoteEntity reviewVote = reviewVoteService.getById(crossRefId);
        if (reviewVote == null) {
            return;
        }
        int current = reviewVote.getVoteCount() != null ? reviewVote.getVoteCount() : 0;
        reviewVote.setVoteCount(Math.max(0, current + delta));
        reviewVoteService.updateById(reviewVote);
    }

    private R persistVote(VoteInfoEntity entity, HttpServletRequest request) {
        prepareVoteEntity(entity, request);
        R dup = rejectDuplicateVote(entity);
        if (dup != null) {
            return dup;
        }
        toupiaoxinxiService.save(entity);
        syncReviewVoteCount(entity.getCrossRefId(), entity.getVoteCount());
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, VoteInfoEntity toupiaoxinxi,
            HttpServletRequest request) {
        String tableName = SessionUtil.getTableName(request);
        if ("student".equals(tableName)) {
            toupiaoxinxi.setStudentNo(SessionUtil.getUsername(request));
        }
        if ("counselor".equals(tableName)) {
            toupiaoxinxi.setCounselorAccount(SessionUtil.getUsername(request));
        }
        QueryWrapper<VoteInfoEntity> ew = new QueryWrapper<>();
        applyCrossFilters(ew, params);
        PageUtils page = toupiaoxinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, toupiaoxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, VoteInfoEntity toupiaoxinxi,
            @RequestParam(required = false) Double piaoshustart,
            @RequestParam(required = false) Double piaoshuend,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date toupiaoshijianstart,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date toupiaoshijianend,
            HttpServletRequest request) {
        QueryWrapper<VoteInfoEntity> ew = new QueryWrapper<>();
        applyCrossFilters(ew, params);
        if (piaoshustart != null) ew.ge("vote_count", piaoshustart);
        if (piaoshuend != null) ew.le("vote_count", piaoshuend);
        if (toupiaoshijianstart != null) ew.ge("vote_time", toupiaoshijianstart);
        if (toupiaoshijianend != null) ew.le("vote_time", toupiaoshijianend);
        PageUtils page = toupiaoxinxiService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, toupiaoxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("后台新增投票")
    @Transactional
    public R save(@RequestBody VoteInfoEntity entity, HttpServletRequest request) {
        return persistVote(entity, request);
    }

    @Override
    @RequestMapping("/add")
    @SysLog("前台新增投票")
    @Transactional
    public R add(@RequestBody VoteInfoEntity entity, HttpServletRequest request) {
        return persistVote(entity, request);
    }

    @RequestMapping("/lists")
    public R lists(VoteInfoEntity toupiaoxinxi) {
        QueryWrapper<VoteInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(toupiaoxinxi, "vote_info"));
        return R.ok().put("data", toupiaoxinxiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(VoteInfoEntity toupiaoxinxi) {
        QueryWrapper<VoteInfoEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(toupiaoxinxi, "vote_info"));
        VoteInfoView view = toupiaoxinxiService.selectView(ew);
        return R.ok("查询投票信息成功").put("data", view);
    }
}

package com.yb.controller;

import java.util.*;
import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.BusinessInfoEntity;
import com.yb.entity.ReviewDiscussionEntity;
import com.yb.entity.view.ReviewDiscussionView;
import com.yb.service.BusinessInfoService;
import com.yb.service.ReviewDiscussionService;
import com.yb.utils.*;

@RestController
@RequestMapping({"/reviewDiscussion", "/discussreviewVote", "/discussbusinessInfo"})
public class ReviewDiscussionController extends BaseController<ReviewDiscussionEntity, ReviewDiscussionService> {

    private static final String REF_REVIEW_VOTE = "review_vote";
    private static final String REF_BUSINESS_INFO = "business_info";

    @Autowired
    private ReviewDiscussionService discusspingyitoupiaoService;
    @Autowired
    private BusinessInfoService businessInfoService;

    @Override
    protected String getTableName() {
        return "review_discussion";
    }

    private String resolveRefTable(HttpServletRequest request) {
        String uri = request != null ? request.getRequestURI() : "";
        if (uri != null && uri.contains("discussbusinessInfo")) {
            return REF_BUSINESS_INFO;
        }
        return REF_REVIEW_VOTE;
    }

    private void applyRefScope(QueryWrapper<ReviewDiscussionEntity> ew, HttpServletRequest request) {
        String refTable = resolveRefTable(request);
        if (REF_BUSINESS_INFO.equals(refTable)) {
            ew.eq("ref_table", REF_BUSINESS_INFO);
        } else {
            ew.and(w -> w.eq("ref_table", REF_REVIEW_VOTE).or().isNull("ref_table"));
        }
    }

    private void applyRefIdFilter(QueryWrapper<ReviewDiscussionEntity> ew, Map<String, Object> params) {
        if (params.containsKey("refid")) {
            ew.eq("ref_id", params.get("refid"));
            params.remove("refid");
        }
        if (params.containsKey("refId")) {
            ew.eq("ref_id", params.get("refId"));
            params.remove("refId");
        }
    }

    /** 兼容旧版前端 sort=addtime 等拼音字段名 */
    private void normalizeSortParams(Map<String, Object> params) {
        if (params == null || params.get("sort") == null) {
            return;
        }
        String sort = params.get("sort").toString();
        if (sort.isEmpty()) {
            return;
        }
        String[] parts = sort.split(",");
        for (int i = 0; i < parts.length; i++) {
            String s = parts[i].trim();
            if ("addtime".equalsIgnoreCase(s)) {
                parts[i] = "add_time";
            } else if ("thumbsupnum".equalsIgnoreCase(s)) {
                parts[i] = "thumbs_up_count";
            } else if ("crazilynum".equalsIgnoreCase(s)) {
                parts[i] = "crazy_count";
            } else if ("istop".equalsIgnoreCase(s)) {
                parts[i] = "is_top";
            }
        }
        params.put("sort", String.join(",", parts));
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ReviewDiscussionEntity entity,
            HttpServletRequest request) {
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<>();
        applyRefScope(ew, request);
        applyRefIdFilter(ew, params);
        normalizeSortParams(params);
        PageUtils page = discusspingyitoupiaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ReviewDiscussionEntity discusspingyitoupiao,
            @RequestParam(required = false) Double thumbsupnumstart,
            @RequestParam(required = false) Double thumbsupnumend,
            @RequestParam(required = false) Double crazilynumstart,
            @RequestParam(required = false) Double crazilynumend,
            @RequestParam(required = false) Double istopstart,
            @RequestParam(required = false) Double istopend,
            HttpServletRequest request) {
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<>();
        applyRefScope(ew, request);
        applyRefIdFilter(ew, params);
        if (thumbsupnumstart != null) ew.ge("thumbs_up_count", thumbsupnumstart);
        if (thumbsupnumend != null) ew.le("thumbs_up_count", thumbsupnumend);
        if (crazilynumstart != null) ew.ge("crazy_count", crazilynumstart);
        if (crazilynumend != null) ew.le("crazy_count", crazilynumend);
        if (istopstart != null) ew.ge("is_top", istopstart);
        if (istopend != null) ew.le("is_top", istopend);
        normalizeSortParams(params);
        PageUtils page = discusspingyitoupiaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discusspingyitoupiao), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ReviewDiscussionEntity discusspingyitoupiao) {
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(discusspingyitoupiao, "review_discussion"));
        return R.ok().put("data", discusspingyitoupiaoService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(ReviewDiscussionEntity discusspingyitoupiao) {
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(discusspingyitoupiao, "review_discussion"));
        ReviewDiscussionView view = discusspingyitoupiaoService.selectView(ew);
        return R.ok("查询评论成功").put("data", view);
    }

    @Override
    @IgnoreAuth
    @RequestMapping("/add")
    @Transactional
    @SysLog("新增评论")
    public R add(@RequestBody ReviewDiscussionEntity entity, HttpServletRequest request) {
        String refTable = resolveRefTable(request);
        if (StringUtils.isNotBlank(entity.getRefTable())) {
            refTable = entity.getRefTable();
        }
        entity.setRefTable(refTable);
        if (entity.getRefId() == null) {
            return R.error(REF_BUSINESS_INFO.equals(refTable)
                    ? "关联项目ID不能为空，请从奖助学金项目进入评论"
                    : "关联投票ID不能为空，请从评议投票列表进入评论页");
        }
        if (entity.getContent() == null || entity.getContent().trim().isEmpty()) {
            return R.error("评论内容不能为空");
        }
        if (entity.getAddTime() == null) {
            entity.setAddTime(new Date());
        }
        if (entity.getThumbsUpCount() == null) {
            entity.setThumbsUpCount(0);
        }
        if (entity.getCrazyCount() == null) {
            entity.setCrazyCount(0);
        }
        if (entity.getIsTop() == null) {
            entity.setIsTop(0);
        }
        discusspingyitoupiaoService.save(entity);
        syncDiscussCount(refTable, entity.getRefId());
        return R.ok();
    }

    private void syncDiscussCount(String refTable, Long refId) {
        if (refId == null) {
            return;
        }
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<ReviewDiscussionEntity>()
                .eq("ref_id", refId)
                .eq("ref_table", refTable);
        int count = (int) discusspingyitoupiaoService.count(ew);
        if (REF_BUSINESS_INFO.equals(refTable)) {
            BusinessInfoEntity biz = businessInfoService.getById(refId);
            if (biz != null) {
                biz.setDiscussCount(count);
                businessInfoService.updateById(biz);
            }
        }
    }

    @Override
    @RequestMapping("/update")
    @Transactional
    @IgnoreAuth
    public R update(@RequestBody ReviewDiscussionEntity discusspingyitoupiao, HttpServletRequest request) {
        discusspingyitoupiaoService.updateById(discusspingyitoupiao);
        return R.ok();
    }

    /**
     * 评论置顶/取消置顶（同一投票下仅保留一条置顶）
     */
    @RequestMapping("/setTop")
    @Transactional
    @SysLog("评论置顶")
    public R setTop(@RequestParam Long id, @RequestParam(defaultValue = "1") Integer isTop) {
        ReviewDiscussionEntity entity = discusspingyitoupiaoService.getById(id);
        if (entity == null) {
            return R.error("评论不存在");
        }
        int topVal = (isTop != null && isTop == 1) ? 1 : 0;
        if (topVal == 1 && entity.getRefId() != null) {
            UpdateWrapper<ReviewDiscussionEntity> uw = new UpdateWrapper<ReviewDiscussionEntity>()
                    .set("is_top", 0)
                    .eq("ref_id", entity.getRefId());
            if (StringUtils.isNotBlank(entity.getRefTable())) {
                uw.eq("ref_table", entity.getRefTable());
            }
            discusspingyitoupiaoService.update(uw);
        }
        entity.setIsTop(topVal);
        discusspingyitoupiaoService.updateById(entity);
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, ReviewDiscussionEntity discusspingyitoupiao,
            HttpServletRequest request, String pre) {
        QueryWrapper<ReviewDiscussionEntity> ew = new QueryWrapper<>();
        applyRefScope(ew, request);
        params.put("sort", "click_time");
        params.put("order", "desc");
        PageUtils page = discusspingyitoupiaoService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discusspingyitoupiao), params), params));
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/delete")
    @Transactional
    @SysLog("删除评论")
    public R delete(@RequestBody Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("请选择要删除的评论");
        }
        for (Long id : ids) {
            ReviewDiscussionEntity entity = discusspingyitoupiaoService.getById(id);
            if (entity != null) {
                String refTable = StringUtils.defaultIfBlank(entity.getRefTable(), REF_REVIEW_VOTE);
                Long refId = entity.getRefId();
                discusspingyitoupiaoService.removeById(id);
                syncDiscussCount(refTable, refId);
            }
        }
        return R.ok();
    }
}

package com.yb.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.entity.BusinessFilingEntity;
import com.yb.entity.EvaluationResultEntity;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.entity.PublicityPeriodEntity;
import com.yb.entity.ReviewVoteEntity;
import com.yb.service.ApplicationInfoService;
import com.yb.service.BusinessFilingService;
import com.yb.service.EvaluationResultService;
import com.yb.service.ObjectionInfoService;
import com.yb.service.FileStorageService;
import com.yb.service.PublicityDocumentService;
import com.yb.service.PublicityPeriodService;
import com.yb.service.ReviewVoteService;
import com.yb.utils.MPUtil;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.utils.R;
import jakarta.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * 公示期管理（教务处）
 */
@RestController
@RequestMapping("/publicityPeriod")
public class PublicityPeriodController extends BaseController<PublicityPeriodEntity, PublicityPeriodService> {

    private static final String STATUS_NOT_STARTED = "未开始";
    private static final String STATUS_ACTIVE = "公示中";
    private static final String STATUS_ENDED = "已结束";
    private static final String STATUS_FILED = "已备案";

    @Autowired
    private PublicityPeriodService publicityPeriodService;
    @Autowired
    private BusinessFilingService businessFilingService;
    @Autowired
    private ObjectionInfoService objectionInfoService;
    @Autowired
    private ApplicationInfoService applicationInfoService;
    @Autowired
    private EvaluationResultService evaluationResultService;
    @Autowired
    private ReviewVoteService reviewVoteService;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private PublicityDocumentService publicityDocumentService;

    @Override
    protected String getTableName() {
        return "publicity_period";
    }

    private void validateAcademic(HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName") != null
                ? request.getSession().getAttribute("tableName").toString() : "";
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        if (!"academic_affairs".equals(tableName) && !"教务".equals(role) && !"users".equals(tableName)) {
            throw new RuntimeException("仅教务处或管理员可操作公示与备案");
        }
    }

    private String currentAccount(HttpServletRequest request) {
        Object u = request.getSession().getAttribute("username");
        return u != null ? u.toString() : "";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, PublicityPeriodEntity entity,
            HttpServletRequest request) {
        QueryWrapper<PublicityPeriodEntity> ew = new QueryWrapper<>();
        PageUtils page = new PageUtils(publicityPeriodService.page(
                new Query<PublicityPeriodEntity>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params)));
        return R.ok().put("data", page);
    }

    /**
     * 前台：学生查看已发布的公示（不含未开始）
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, PublicityPeriodEntity entity,
            HttpServletRequest request) {
        QueryWrapper<PublicityPeriodEntity> ew = new QueryWrapper<>();
        ew.in("status", STATUS_ACTIVE, STATUS_ENDED, STATUS_FILED);
        PageUtils page = new PageUtils(publicityPeriodService.page(
                new Query<PublicityPeriodEntity>(params).getPage(),
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params)));
        return R.ok().put("data", page);
    }

    @Override
    @RequestMapping("/save")
    @SysLog("新增公示期")
    public R save(@RequestBody PublicityPeriodEntity entity, HttpServletRequest request) {
        validateAcademic(request);
        normalizePeriod(entity, request, true);
        publicityPeriodService.save(entity);
        return R.ok().put("data", entity.getId());
    }

    @Override
    @RequestMapping("/update")
    @SysLog("修改公示期")
    public R update(@RequestBody PublicityPeriodEntity entity, HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity existing = publicityPeriodService.getById(entity.getId());
        if (existing == null) {
            return R.error("公示期不存在");
        }
        if (STATUS_FILED.equals(existing.getStatus())) {
            return R.error("已备案的公示期不可修改");
        }
        if (STATUS_ACTIVE.equals(existing.getStatus())) {
            return R.error("公示进行中，请先结束公示再修改");
        }
        entity.setCreatorAccount(existing.getCreatorAccount());
        entity.setStatus(existing.getStatus());
        publicityPeriodService.updateById(entity);
        return R.ok();
    }

    private void normalizePeriod(PublicityPeriodEntity entity, HttpServletRequest request, boolean isNew) {
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus(STATUS_NOT_STARTED);
        }
        if (StringUtils.isBlank(entity.getBusinessType())) {
            entity.setBusinessType("奖助学金评定");
        }
        if (isNew) {
            entity.setCreatorAccount(currentAccount(request));
            entity.setAddTime(new Date());
        }
        if (entity.getStartTime() != null && entity.getEndTime() != null
                && entity.getEndTime().before(entity.getStartTime())) {
            throw new RuntimeException("公示结束时间不能早于开始时间");
        }
    }

    /**
     * 启动公示（进入公示期）
     */
    @RequestMapping("/activate/{id}")
    @Transactional
    @SysLog("启动公示期")
    public R activate(@PathVariable Long id, HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity entity = publicityPeriodService.getById(id);
        if (entity == null) {
            return R.error("公示期不存在");
        }
        if (STATUS_FILED.equals(entity.getStatus())) {
            return R.error("该公示已备案，无法再次启动");
        }
        Date now = new Date();
        PublicityPeriodEntity closeOthers = new PublicityPeriodEntity();
        closeOthers.setStatus(STATUS_ENDED);
        publicityPeriodService.update(closeOthers,
                new QueryWrapper<PublicityPeriodEntity>().eq("status", STATUS_ACTIVE));
        entity.setStatus(STATUS_ACTIVE);
        if (entity.getStartTime() == null || entity.getStartTime().after(now)) {
            entity.setStartTime(now);
        }
        String fileWarn = null;
        if (StringUtils.isBlank(entity.getPublicityFile())) {
            try {
                Map<String, String> doc = publicityDocumentService.generateHtmlDocument(entity);
                entity.setPublicityFile(doc.get("publicityFile"));
                entity.setPublicityFileName(doc.get("publicityFileName"));
            } catch (Exception e) {
                fileWarn = "公示文件自动生成失败，请手动上传或生成：" + e.getMessage();
            }
        }
        publicityPeriodService.updateById(entity);
        if (fileWarn != null) {
            return R.ok("公示已启动。" + fileWarn);
        }
        return R.ok("公示已启动，师生可在公示期内查看下载公示文件并提交反馈意见（异议）");
    }

    /**
     * 上传公示文件（PDF/Word/HTML 等）
     */
    @RequestMapping("/uploadPublicityFile/{id}")
    @SysLog("上传公示文件")
    public R uploadPublicityFile(@PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity period = publicityPeriodService.getById(id);
        if (period == null) {
            return R.error("公示期不存在");
        }
        if (STATUS_FILED.equals(period.getStatus())) {
            return R.error("已备案的公示期不可更换公示文件");
        }
        try {
            if (file.isEmpty()) {
                return R.error("上传文件不能为空");
            }
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                return R.error("文件名不合法");
            }
            originalFilename = URLDecoder.decode(originalFilename, StandardCharsets.UTF_8);
            String fileExt = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            String storageName = "publicity_" + id + "_" + System.currentTimeMillis() + "_"
                    + new Random().nextInt(1000) + "." + fileExt;
            fileStorageService.save(file, storageName);
            period.setPublicityFile("upload/" + storageName);
            period.setPublicityFileName(originalFilename);
            publicityPeriodService.updateById(period);
            return R.ok("公示文件上传成功").put("data", period);
        } catch (Exception e) {
            return R.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 根据系统数据自动生成 HTML 公示文件
     */
    @RequestMapping("/generatePublicityFile/{id}")
    @SysLog("生成公示文件")
    public R generatePublicityFile(@PathVariable Long id, HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity period = publicityPeriodService.getById(id);
        if (period == null) {
            return R.error("公示期不存在");
        }
        if (STATUS_FILED.equals(period.getStatus())) {
            return R.error("已备案的公示期不可重新生成公示文件");
        }
        try {
            Map<String, String> doc = publicityDocumentService.generateHtmlDocument(period);
            period.setPublicityFile(doc.get("publicityFile"));
            period.setPublicityFileName(doc.get("publicityFileName"));
            publicityPeriodService.updateById(period);
            return R.ok("公示文件已生成").put("data", period);
        } catch (Exception e) {
            return R.error("生成失败：" + e.getMessage());
        }
    }

    /**
     * 结束公示
     */
    @RequestMapping("/close/{id}")
    @Transactional
    @SysLog("结束公示期")
    public R close(@PathVariable Long id, HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity entity = publicityPeriodService.getById(id);
        if (entity == null) {
            return R.error("公示期不存在");
        }
        if (!STATUS_ACTIVE.equals(entity.getStatus())) {
            return R.error("仅公示中的记录可结束");
        }
        entity.setStatus(STATUS_ENDED);
        Date now = new Date();
        if (entity.getEndTime() == null || entity.getEndTime().after(now)) {
            entity.setEndTime(now);
        }
        publicityPeriodService.updateById(entity);
        return R.ok("公示已结束，可进行全业务数据备案");
    }

    /**
     * 全业务数据备案：汇总全校相关业务数据并生成备案记录
     */
    @RequestMapping("/file/{id}")
    @Transactional
    @SysLog("执行业务数据备案")
    public R file(@PathVariable Long id, HttpServletRequest request) {
        validateAcademic(request);
        PublicityPeriodEntity period = publicityPeriodService.getById(id);
        if (period == null) {
            return R.error("公示期不存在");
        }
        if (STATUS_FILED.equals(period.getStatus())) {
            return R.error("该公示期已完成备案");
        }
        if (STATUS_ACTIVE.equals(period.getStatus())) {
            return R.error("请先结束公示，再执行备案");
        }

        int appCount = (int) applicationInfoService.count(new QueryWrapper<ApplicationInfoEntity>());
        int evalCount = (int) evaluationResultService.count(new QueryWrapper<EvaluationResultEntity>());
        int voteCount = (int) reviewVoteService.count(new QueryWrapper<ReviewVoteEntity>());
        QueryWrapper<ObjectionInfoEntity> objEw = new QueryWrapper<ObjectionInfoEntity>()
                .eq("publicity_period_id", id);
        int objectionCount = (int) objectionInfoService.count(objEw);
        if (objectionCount == 0 && period.getStartTime() != null && period.getEndTime() != null) {
            objectionCount = (int) objectionInfoService.count(new QueryWrapper<ObjectionInfoEntity>()
                    .ge("appeal_time", period.getStartTime())
                    .le("appeal_time", period.getEndTime()));
        }

        String filingNo = "BA" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        BusinessFilingEntity filing = new BusinessFilingEntity();
        filing.setFilingNo(filingNo);
        filing.setTitle(period.getTitle() + " - 全校业务数据备案");
        filing.setPublicityPeriodId(id);
        filing.setSchoolYear(new SimpleDateFormat("yyyy").format(new Date()));
        filing.setBusinessType(period.getBusinessType());
        filing.setApplicationCount(appCount);
        filing.setEvaluationCount(evalCount);
        filing.setReviewVoteCount(voteCount);
        filing.setObjectionCount(objectionCount);
        filing.setSummary(String.format(
                "备案范围：申请信息 %d 条，评定结果 %d 条，评议投票 %d 条；本公示期收到反馈意见（异议）%d 条。",
                appCount, evalCount, voteCount, objectionCount));
        filing.setFilingStatus("已备案");
        filing.setCreatorAccount(currentAccount(request));
        filing.setFilingTime(new Date());
        filing.setAddTime(new Date());
        businessFilingService.save(filing);

        period.setStatus(STATUS_FILED);
        publicityPeriodService.updateById(period);
        return R.ok("备案完成").put("data", filing);
    }

    /**
     * 公示期内的反馈意见（异议列表）
     */
    @RequestMapping("/feedback")
    public R feedback(@RequestParam Map<String, Object> params,
            @RequestParam(required = false) Long publicityPeriodId,
            HttpServletRequest request) {
        validateAcademic(request);
        QueryWrapper<ObjectionInfoEntity> ew = new QueryWrapper<>();
        if (publicityPeriodId != null) {
            ew.eq("publicity_period_id", publicityPeriodId);
        } else {
            PublicityPeriodEntity active = findActivePeriod();
            if (active != null) {
                ew.and(w -> w.eq("publicity_period_id", active.getId()).or()
                        .eq("feedback_source", "公示期反馈")
                        .between("appeal_time", active.getStartTime(), active.getEndTime()));
            } else {
                ew.eq("feedback_source", "公示期反馈");
            }
        }
        PageUtils page = new PageUtils(objectionInfoService.page(
                new Query<ObjectionInfoEntity>(params).getPage(),
                MPUtil.sort(ew, params)));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/active")
    public R active() {
        PublicityPeriodEntity active = findActivePeriod();
        return R.ok().put("data", active);
    }

    private PublicityPeriodEntity findActivePeriod() {
        Date now = new Date();
        return publicityPeriodService.getOne(new QueryWrapper<PublicityPeriodEntity>()
                .eq("status", STATUS_ACTIVE)
                .le("start_time", now)
                .ge("end_time", now)
                .orderByDesc("id")
                .last("limit 1"));
    }
}

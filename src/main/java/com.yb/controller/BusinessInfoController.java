package com.yb.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import java.lang.*;
import java.math.*;
import com.yb.utils.*;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;

import com.yb.entity.BusinessInfoEntity;
import com.yb.entity.view.BusinessInfoView;

import com.yb.service.BusinessInfoService;
import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.MPUtil;
import com.yb.utils.MapUtils;
import com.yb.utils.CommonUtil;
import java.io.IOException;
import com.yb.service.StoreupService;
import com.yb.entity.StoreupEntity;

/**
 * 业务信息
 * 后端接口
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
@RestController
@RequestMapping("/businessInfo")
public class BusinessInfoController {

    private void normalizeProjectDefaults(BusinessInfoEntity entity) {
        if (entity.getStoreupCount() == null) {
            entity.setStoreupCount(0);
        }
        if (entity.getDiscussCount() == null) {
            entity.setDiscussCount(0);
        }
    }

    private void normalizeProjectAmount(BusinessInfoEntity entity) {
        normalizeProjectDefaults(entity);
        if (entity == null) {
            return;
        }
        String cat = entity.getProjectCategory();
        if ("优秀干部".equals(cat) || "其他".equals(cat)) {
            entity.setAmount(0.0);
        }
    }
    @Autowired
    private BusinessInfoService yewuxinxiService;

    @Autowired
    private StoreupService storeupService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,BusinessInfoEntity yewuxinxi,
		HttpServletRequest request){
        //设置查询条件
        QueryWrapper<BusinessInfoEntity> ew = new QueryWrapper<BusinessInfoEntity>();


        //查询结果
		PageUtils page = yewuxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yewuxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }


    /**
     * 前台列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,BusinessInfoEntity yewuxinxi,
                @RequestParam(required = false) Double jinestart,
                @RequestParam(required = false) Double jineend,
                @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss") Date clicktimestart,
                @RequestParam(required = false) @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss") Date clicktimeend,
                @RequestParam(required = false) Double storeupnumstart,
                @RequestParam(required = false) Double storeupnumend,
		HttpServletRequest request){
        //设置查询条件
        QueryWrapper<BusinessInfoEntity> ew = new QueryWrapper<BusinessInfoEntity>();
        if(jinestart!=null) ew.ge("amount", jinestart);
        if(jineend!=null) ew.le("amount", jineend);
        if(clicktimestart!=null) ew.ge("click_time", clicktimestart);
        if(clicktimeend!=null) ew.le("click_time", clicktimeend);
        if(storeupnumstart!=null) ew.ge("storeupCount", storeupnumstart);
        if(storeupnumend!=null) ew.le("storeupCount", storeupnumend);

        //查询结果
		PageUtils page = yewuxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yewuxinxi), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }




	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( BusinessInfoEntity yewuxinxi){
       	QueryWrapper<BusinessInfoEntity> ew = new QueryWrapper<BusinessInfoEntity>();
      	ew.allEq(MPUtil.allEQMapPre( yewuxinxi, "business_info"));
        return R.ok().put("data", yewuxinxiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(BusinessInfoEntity yewuxinxi){
        QueryWrapper< BusinessInfoEntity> ew = new QueryWrapper< BusinessInfoEntity>();
 		ew.allEq(MPUtil.allEQMapPre( yewuxinxi, "business_info"));
		BusinessInfoView yewuxinxiView =  yewuxinxiService.selectView(ew);
		return R.ok("查询业务信息成功").put("data", yewuxinxiView);
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        BusinessInfoEntity yewuxinxi = yewuxinxiService.getById(id);
		yewuxinxi.setClickTime(new Date());
		yewuxinxiService.updateById(yewuxinxi);
        yewuxinxi = yewuxinxiService.selectView(new QueryWrapper<BusinessInfoEntity>().eq("id", id));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(yewuxinxi,deSens);
        return R.ok().put("data", yewuxinxi);
    }

    /**
     * 前台详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        BusinessInfoEntity yewuxinxi = yewuxinxiService.getById(id);
		yewuxinxi.setClickTime(new Date());
		yewuxinxiService.updateById(yewuxinxi);
        yewuxinxi = yewuxinxiService.selectView(new QueryWrapper<BusinessInfoEntity>().eq("id", id));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(yewuxinxi,deSens);
        return R.ok().put("data", yewuxinxi);
    }




    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("新增业务信息")
    public R save(@RequestBody BusinessInfoEntity yewuxinxi, HttpServletRequest request){
        normalizeProjectAmount(yewuxinxi);
        yewuxinxiService.save(yewuxinxi);
        return R.ok().put("data",yewuxinxi.getId());
    }

    /**
     * 前台保存
     */
    @SysLog("新增业务信息")
    @RequestMapping("/add")
    public R add(@RequestBody BusinessInfoEntity yewuxinxi, HttpServletRequest request){
        normalizeProjectAmount(yewuxinxi);
        yewuxinxiService.save(yewuxinxi);
        return R.ok().put("data",yewuxinxi.getId());
    }
    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改业务信息")
    public R update(@RequestBody BusinessInfoEntity incoming, HttpServletRequest request){
        if (incoming.getId() == null) {
            return R.error("缺少项目ID");
        }
        BusinessInfoEntity existing = yewuxinxiService.getById(incoming.getId());
        if (existing == null) {
            return R.error("项目不存在");
        }
        normalizeProjectAmount(incoming);
        mergeBusinessInfo(existing, incoming);
        yewuxinxiService.updateById(existing);
        return R.ok();
    }

    /** 仅合并请求中非空字段，避免旧字段或空值覆盖已上传的所需文件等 */
    private void mergeBusinessInfo(BusinessInfoEntity target, BusinessInfoEntity source) {
        if (StringUtils.isNotBlank(source.getBusinessName())) {
            target.setBusinessName(source.getBusinessName());
        }
        if (source.getAmount() != null) {
            target.setAmount(source.getAmount());
        }
        if (StringUtils.isNotBlank(source.getRequiredFile())) {
            target.setRequiredFile(source.getRequiredFile());
        }
        if (StringUtils.isNotBlank(source.getPicture())) {
            target.setPicture(source.getPicture());
        }
        if (StringUtils.isNotBlank(source.getProjectCategory())) {
            target.setProjectCategory(source.getProjectCategory());
        }
        if (source.getStoreupCount() != null) {
            target.setStoreupCount(source.getStoreupCount());
        }
        if (source.getClickTime() != null) {
            target.setClickTime(source.getClickTime());
        }
    }
    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除业务信息")
    public R delete(@RequestBody Long[] ids){
        yewuxinxiService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }

	/**
     * 前台智能排序
     */
	@IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params,BusinessInfoEntity yewuxinxi, HttpServletRequest request,String pre){
        QueryWrapper<BusinessInfoEntity> ew = new QueryWrapper<BusinessInfoEntity>();
        Map<String, Object> newMap = new HashMap<String, Object>();
        Map<String, Object> param = new HashMap<String, Object>();
        // 组装参数
		Iterator<Map.Entry<String, Object>> it = param.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, Object> entry = it.next();
			String key = entry.getKey();
			String newKey = entry.getKey();
			if (pre.endsWith(".")) {
				newMap.put(pre + newKey, entry.getValue());
			} else if (StringUtils.isEmpty(pre)) {
				newMap.put(newKey, entry.getValue());
			} else {
				newMap.put(pre + "." + newKey, entry.getValue());
			}
		}
		params.put("sort", "click_time");
        params.put("order", "desc");

		PageUtils page = yewuxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yewuxinxi), params), params));
        return R.ok().put("data", page);
    }


    /**
    * 协同算法（按收藏推荐）
    */
    @RequestMapping("/autoSort2")
    public R autoSort2(@RequestParam Map<String, Object> params,BusinessInfoEntity yewuxinxi, HttpServletRequest request){
        String userId = request.getSession().getAttribute("userId").toString();
        String inteltypeColumn = "businessName";
        // 查询收藏集合
        List<StoreupEntity> storeups = storeupService.list(new QueryWrapper<StoreupEntity>().eq("type", 1).eq("user_id", userId).eq("table_name", "business_info").orderByDesc("add_time"));
        List<String> inteltypes = new ArrayList<String>();
        Integer limit = params.get("limit")==null?10:Integer.parseInt(params.get("limit").toString());
        List<BusinessInfoEntity> yewuxinxiList = new ArrayList<BusinessInfoEntity>();
        //去重
        if(storeups!=null && storeups.size()>0) {
            List<String> typeList = new ArrayList<String>();
            for(StoreupEntity s : storeups) {
                if(typeList.contains(s.getIntelType())) continue;
                typeList.add(s.getIntelType());
                yewuxinxiList.addAll(yewuxinxiService.list(new QueryWrapper<BusinessInfoEntity>().eq(inteltypeColumn, s.getIntelType())));
            }
        }
        QueryWrapper<BusinessInfoEntity> ew = new QueryWrapper<BusinessInfoEntity>();
        params.put("sort", "id");
        params.put("order", "desc");
        // 根据协同结果查询结果并返回
        PageUtils page = yewuxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yewuxinxi), params), params));
        List<BusinessInfoEntity> pageList = (List<BusinessInfoEntity>)page.getList();
        if(yewuxinxiList.size()<limit) {
            int toAddNum = (limit-yewuxinxiList.size())<=pageList.size()?(limit-yewuxinxiList.size()):pageList.size();
            for(BusinessInfoEntity o1 : pageList) {
                boolean addFlag = true;
                for(BusinessInfoEntity o2 : yewuxinxiList) {
                    if(o1.getId().intValue()==o2.getId().intValue()) {
                        addFlag = false;
                        break;
                    }
                }
                if(addFlag) {
                    yewuxinxiList.add(o1);
                    if(--toAddNum==0) break;
                }
            }
        } else if(yewuxinxiList.size()>limit) {
            yewuxinxiList = yewuxinxiList.subList(0, limit);
        }
        page.setList(yewuxinxiList);
        return R.ok().put("data", page);
    }


    // hasAlipay:否




}

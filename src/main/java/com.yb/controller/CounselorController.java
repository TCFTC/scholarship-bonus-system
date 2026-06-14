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
import com.yb.service.TokenService;
import com.yb.entity.TokenEntity;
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

import com.yb.entity.CounselorEntity;
import com.yb.entity.view.CounselorView;

import com.yb.service.CounselorService;
import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.MPUtil;
import com.yb.utils.MapUtils;
import com.yb.utils.CommonUtil;
import java.io.IOException;

/**
 * 辅导员
 * 后端接口
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
@RestController
@RequestMapping("/counselor")
public class CounselorController {
    @Autowired
    private CounselorService fudaoyuanService;
	@Autowired
	private TokenService tokenService;
	/**
	 * 登录
	 */
	@IgnoreAuth
	@RequestMapping(value = "/login")
	public R login(String username, String password, String captcha, HttpServletRequest request) {
		// 根据登录查询用户信息
        CounselorEntity u = fudaoyuanService.getOne(new QueryWrapper<CounselorEntity>().eq("counselor_account", username));
        if(u==null || !u.getPassword().equals(password)) {
            //账号或密码不正确提示
			return R.error("账号或密码不正确");
		}
        // 获取登录token
		String token = tokenService.generateToken(Long.parseLong(u.getCounselorAccount()), username,"counselor",  "辅导员" );
        //返回token
		return R.ok().put("token", token);
	}
	/**
     * 注册
     */
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody CounselorEntity fudaoyuan){
    	//ValidatorUtils.validateEntity(fudaoyuan);
        //根据登录账号获取用户信息判断是否存在该用户，否则返回错误信息
    	CounselorEntity u = fudaoyuanService.getOne(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()));
		if(u!=null) {
			return R.error("注册用户已存在");
		}
        //判断是否存在相同辅导账号，否则返回错误信息
        if(fudaoyuanService.count(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()))>0) {
            return R.error("辅导账号已存在");
        }
        //保存用户
        fudaoyuanService.save(fudaoyuan);
        return R.ok();
    }
	/**
	 * 退出
	 */
	@RequestMapping("/logout")
	public R logout(HttpServletRequest request) {
		request.getSession().invalidate();
		return R.ok("退出成功");
	}

	/**
     * 获取用户的session用户信息
     */
    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request){
    	Long id = (Long)request.getSession().getAttribute("userId");
        CounselorEntity u = fudaoyuanService.getById(id);
        return R.ok().put("data", u);
    }

    /**
     * 密码重置
     */
    @IgnoreAuth
	@RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request){
    	//根据登录账号判断是否存在用户信息，否则返回错误信息
        CounselorEntity u = fudaoyuanService.getOne(new QueryWrapper<CounselorEntity>().eq("counselor_account", username));
    	if(u==null) {
    		return R.error("账号不存在");
    	}
        //重置密码为123456
        u.setPassword("123456");
        fudaoyuanService.updateById(u);
        return R.ok("密码已重置为：123456");
    }

    /**
     * 获取账号列表
     */
    @RequestMapping("/accountList")
    public R getAccountList(@RequestParam Map<String, Object> params,CounselorEntity fudaoyuan){
        QueryWrapper<CounselorEntity> ew = new QueryWrapper<CounselorEntity>();
        QueryWrapper<CounselorEntity> wrapper =MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, fudaoyuan), params), params);
        List<Map> list = fudaoyuanService.list(wrapper).stream().map(v -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", v.getCounselorAccount());
            map.put("account", v.getCounselorAccount());
            return map;
        }).collect(Collectors.toList());
        return R.ok().put("data", list);
    }






    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,CounselorEntity fudaoyuan,
		HttpServletRequest request){
        //设置查询条件
        QueryWrapper<CounselorEntity> ew = new QueryWrapper<CounselorEntity>();


        //查询结果
		PageUtils page = fudaoyuanService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, fudaoyuan), params), params));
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
    public R list(@RequestParam Map<String, Object> params,CounselorEntity fudaoyuan,
		HttpServletRequest request){
        //设置查询条件
        QueryWrapper<CounselorEntity> ew = new QueryWrapper<CounselorEntity>();

        //查询结果
		PageUtils page = fudaoyuanService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, fudaoyuan), params), params));
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(page,deSens);
        return R.ok().put("data", page);
    }




	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( CounselorEntity fudaoyuan){
       	QueryWrapper<CounselorEntity> ew = new QueryWrapper<CounselorEntity>();
      	ew.allEq(MPUtil.allEQMapPre( fudaoyuan, "counselor"));
        return R.ok().put("data", fudaoyuanService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(CounselorEntity fudaoyuan){
        QueryWrapper< CounselorEntity> ew = new QueryWrapper< CounselorEntity>();
 		ew.allEq(MPUtil.allEQMapPre( fudaoyuan, "counselor"));
		CounselorView fudaoyuanView =  fudaoyuanService.selectView(ew);
		return R.ok("查询辅导员成功").put("data", fudaoyuanView);
    }

    /**
     * 后台详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        CounselorEntity fudaoyuan = fudaoyuanService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(fudaoyuan,deSens);
        return R.ok().put("data", fudaoyuan);
    }

    /**
     * 前台详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        CounselorEntity fudaoyuan = fudaoyuanService.getById(id);
        Map<String, String> deSens = new HashMap<>();
        //给需要脱敏的字段脱敏
        DeSensUtil.desensitize(fudaoyuan,deSens);
        return R.ok().put("data", fudaoyuan);
    }




    /**
     * 后台保存
     */
    @RequestMapping("/save")
    @SysLog("新增辅导员")
    public R save(@RequestBody CounselorEntity fudaoyuan, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(fudaoyuanService.count(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()))>0) {
            return R.error("辅导账号已存在");
        }
        //ValidatorUtils.validateEntity(fudaoyuan);
        //验证账号唯一性，否则返回错误信息
        CounselorEntity u = fudaoyuanService.getOne(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()));
        if(u!=null) {
            return R.error("用户已存在");
        }
        fudaoyuanService.save(fudaoyuan);
        return R.ok().put("data", fudaoyuan.getCounselorAccount());
    }

    /**
     * 前台保存
     */
    @SysLog("新增辅导员")
    @RequestMapping("/add")
    public R add(@RequestBody CounselorEntity fudaoyuan, HttpServletRequest request){
        //验证字段唯一性，否则返回错误信息
        if(fudaoyuanService.count(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()))>0) {
            return R.error("辅导账号已存在");
        }
        //ValidatorUtils.validateEntity(fudaoyuan);
        //验证账号唯一性，否则返回错误信息
        CounselorEntity u = fudaoyuanService.getOne(new QueryWrapper<CounselorEntity>().eq("counselor_account", fudaoyuan.getCounselorAccount()));
        if(u!=null) {
            return R.error("用户已存在");
        }
        fudaoyuanService.save(fudaoyuan);
        return R.ok().put("data", fudaoyuan.getCounselorAccount());
    }
    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改辅导员")
    public R update(@RequestBody CounselorEntity fudaoyuan, HttpServletRequest request){
        //全部更新
        fudaoyuanService.updateById(fudaoyuan);
        if(null!=fudaoyuan.getCounselorAccount())
        {
            // 修改token
            TokenEntity tokenEntity = new TokenEntity();
            tokenEntity.setUsername(fudaoyuan.getCounselorAccount());
            tokenService.update(tokenEntity, new UpdateWrapper<TokenEntity>().eq("user_id", fudaoyuan.getCounselorAccount()));
        }
        return R.ok();
    }





    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除辅导员")
    public R delete(@RequestBody Long[] ids){
        fudaoyuanService.removeBatchByIds(Arrays.asList(ids));
        return R.ok();
    }





    // hasAlipay:否




}

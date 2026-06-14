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

import com.yb.entity.StudentEntity;
import com.yb.entity.view.StudentView;

import com.yb.service.StudentService;
import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.MPUtil;
import com.yb.utils.MapUtils;
import com.yb.utils.CommonUtil;
import java.io.IOException;
import com.yb.service.SmsVerificationCodeService;
import com.yb.entity.SmsVerificationCodeEntity;
import com.yb.utils.EmailUtil;

/**
 * 学生
 * 后端接口
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@RestController
@RequestMapping("/student")
public class StudentController {
    @Autowired
    private StudentService xueshengService;
    @Autowired
    private SmsVerificationCodeService smsregistercodeService;
    @Autowired
    private EmailUtil emailUtil;





		@Autowired
		private TokenService tokenService;

		/**
		 * 登录
		 */
		@IgnoreAuth
		@RequestMapping(value = "/login")
		public R login(String username, String password, String captcha, HttpServletRequest request) {
			// 根据登录查询用户信息
	        StudentEntity u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", username));
	        if(u==null || !u.getPassword().equals(password)) {
	            //账号或密码不正确提示
				return R.error("账号或密码不正确");
			}
	        // 获取登录token
			String token = tokenService.generateToken(u.getId(), username,"student",  "学生" );
	        //返回token
			return R.ok().put("token", token);
		}



		/**
	     * 注册
	     */
		@IgnoreAuth
		@RequestMapping(value = "/register")
	    public R register(@RequestBody StudentEntity xuesheng, @RequestParam(required = false) String smscode,
	            @RequestParam(required = false) String emailcode, @RequestParam(required = false) String email){
	    	//ValidatorUtils.validateEntity(xuesheng);
	        //根据登录账号获取用户信息判断是否存在该用户，否则返回错误信息
	    	StudentEntity u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()));
			if(u!=null) {
				return R.error("注册用户已存在");
			}
	        //判断是否存在相同学号，否则返回错误信息
	        if(xueshengService.count(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()))>0) {
	            return R.error("学号已存在");
	        }
	        boolean isEmailReg = (emailcode != null && email != null);
	        if (isEmailReg) {
	            // 邮箱注册：判断邮箱是否已被注册
	            u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("phone", email));
	            if(u!=null) {
	                return R.error("邮箱已被注册");
	            }
	            // 验证邮箱验证码
	            List<SmsVerificationCodeEntity> codeList = smsregistercodeService.list(new QueryWrapper<SmsVerificationCodeEntity>().eq("role", "学生").eq("phone", email).orderByDesc("add_time"));
	            boolean validate = false;
	            if(codeList!=null && codeList.size()>0) {
	                if(codeList.get(0).getCode().equals(emailcode)) {
	                    validate = true;
	                }
	            }
	            if(!validate) return R.error("邮箱验证码不正确");
	            xuesheng.setPhone(email);
	        } else {
	            // 判断是否存在相同手机号
	            u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("phone", xuesheng.getPhone()));
	            if(u!=null) {
	                return R.error("手机已被注册");
	            }
	            // 判断验证码是否正确
	            List<SmsVerificationCodeEntity> smsregistercodeList = smsregistercodeService.list(new QueryWrapper<SmsVerificationCodeEntity>().eq("role", "学生").eq("phone", xuesheng.getPhone()).orderByDesc("add_time"));
	            boolean smsValidate = false;
	            if(smsregistercodeList!=null && smsregistercodeList.size()>0) {
	                if(smsregistercodeList.get(0).getCode().equals(smscode)) {
	                    smsValidate = true;
	                }
	            }
	            if(!smsValidate) return R.error("短信验证码不正确");
	        }
			Long uId = new Date().getTime();
			xuesheng.setId(uId);
	        //保存用户
	        xueshengService.save(xuesheng);
	        return R.ok();
	    }
	    /**
	     * 发送邮箱验证码
	     */
	    @IgnoreAuth
	    @RequestMapping("/sendemail")
	    public R sendemail(@RequestParam String email){
	        String code = CommonUtil.getRandomNumber(6);
	        SmsVerificationCodeEntity smsregistercode = new SmsVerificationCodeEntity();
	        smsregistercode.setCode(code);
	        smsregistercode.setRole("学生");
	        smsregistercode.setPhone(email);
	        smsregistercodeService.save(smsregistercode);
        boolean sent = emailUtil.sendEmail(email, "奖助学金管理系统 - 注册验证码", "您的验证码是：" + code + "，5分钟内有效。");
        if (!sent) {
            String err = emailUtil.getLastError();
            return R.ok("邮件平台未配置，开发模式返回验证码")
                    .put("data", code)
                    .put("smsError", err != null ? err : "邮件发送失败");
        }
	        return R.ok().put("data", code);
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
	        StudentEntity u = xueshengService.getById(id);
	        return R.ok().put("data", u);
	    }

	    /**
	     * 密码重置
	     */
	    @IgnoreAuth
		@RequestMapping(value = "/resetPass")
	    public R resetPass(String username, HttpServletRequest request){
	    	//根据登录账号判断是否存在用户信息，否则返回错误信息
	        StudentEntity u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", username));
	    	if(u==null) {
	    		return R.error("账号不存在");
	    	}
	        //重置密码为123456
	        u.setPassword("123456");
	        xueshengService.updateById(u);
	        return R.ok("密码已重置为：123456");
	    }

	    /**
	     * 获取账号列表
	     */
	    @RequestMapping("/accountList")
	    public R getAccountList(@RequestParam Map<String, Object> params,StudentEntity xuesheng){
	        QueryWrapper<StudentEntity> ew = new QueryWrapper<StudentEntity>();
	        QueryWrapper<StudentEntity> wrapper =MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, xuesheng), params), params);
	        List<Map> list = xueshengService.list(wrapper).stream().map(v -> {
	            Map<String, Object> map = new HashMap<>();
	            map.put("id", v.getId());
	            map.put("account", v.getStudentNo());
	            return map;
	        }).collect(Collectors.toList());
	        return R.ok().put("data", list);
	    }
	    /**
	     * 后台列表
	     */
	    @RequestMapping("/page")
	    public R page(@RequestParam Map<String, Object> params,StudentEntity xuesheng,
			HttpServletRequest request){
	        //设置查询条件
	        QueryWrapper<StudentEntity> ew = new QueryWrapper<StudentEntity>();


	        //查询结果
			PageUtils page = xueshengService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, xuesheng), params), params));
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
	    public R list(@RequestParam Map<String, Object> params,StudentEntity xuesheng,
	                @RequestParam(required = false) Double xuefenstart,
	                @RequestParam(required = false) Double xuefenend,
			HttpServletRequest request){
	        //设置查询条件
	        QueryWrapper<StudentEntity> ew = new QueryWrapper<StudentEntity>();
	        if(xuefenstart!=null) ew.ge("credit", xuefenstart);
	        if(xuefenend!=null) ew.le("credit", xuefenend);

	        //查询结果
			PageUtils page = xueshengService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, xuesheng), params), params));
	        Map<String, String> deSens = new HashMap<>();
	        //给需要脱敏的字段脱敏
	        DeSensUtil.desensitize(page,deSens);
	        return R.ok().put("data", page);
	    }




		/**
	     * 列表
	     */
	    @RequestMapping("/lists")
	    public R list( StudentEntity xuesheng){
	       	QueryWrapper<StudentEntity> ew = new QueryWrapper<StudentEntity>();
	      	ew.allEq(MPUtil.allEQMapPre( xuesheng, "student"));
	        return R.ok().put("data", xueshengService.selectListView(ew));
	    }

		 /**
	     * 查询
	     */
	    @RequestMapping("/query")
	    public R query(StudentEntity xuesheng){
	        QueryWrapper< StudentEntity> ew = new QueryWrapper< StudentEntity>();
	 		ew.allEq(MPUtil.allEQMapPre( xuesheng, "student"));
			StudentView xueshengView =  xueshengService.selectView(ew);
			return R.ok("查询学生成功").put("data", xueshengView);
	    }

	    /**
	     * 后台详情
	     */
	    @RequestMapping("/info/{id}")
	    public R info(@PathVariable("id") Long id){
	        StudentEntity xuesheng = xueshengService.getById(id);
	        Map<String, String> deSens = new HashMap<>();
	        //给需要脱敏的字段脱敏
	        DeSensUtil.desensitize(xuesheng,deSens);
	        return R.ok().put("data", xuesheng);
	    }

	    /**
	     * 前台详情
	     */
		@IgnoreAuth
	    @RequestMapping("/detail/{id}")
	    public R detail(@PathVariable("id") Long id){
	        StudentEntity xuesheng = xueshengService.getById(id);
	        Map<String, String> deSens = new HashMap<>();
	        //给需要脱敏的字段脱敏
	        DeSensUtil.desensitize(xuesheng,deSens);
	        return R.ok().put("data", xuesheng);
	    }





	    /**
	     * 后台保存
	     */
	    @RequestMapping("/save")
	    @SysLog("新增学生")
	    public R save(@RequestBody StudentEntity xuesheng, HttpServletRequest request){
	        //验证字段唯一性，否则返回错误信息
	        if(xueshengService.count(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()))>0) {
	            return R.error("学号已存在");
	        }
	        //ValidatorUtils.validateEntity(xuesheng);
	        //验证账号唯一性，否则返回错误信息
	        StudentEntity u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()));
	        if(u!=null) {
	            return R.error("用户已存在");
	        }
	    	xuesheng.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
			xuesheng.setId(new Date().getTime());
	        xueshengService.save(xuesheng);
	        return R.ok().put("data",xuesheng.getId());
	    }

	    /**
	     * 前台保存
	     */
	    @SysLog("新增学生")
	    @RequestMapping("/add")
	    public R add(@RequestBody StudentEntity xuesheng, HttpServletRequest request){
	        //验证字段唯一性，否则返回错误信息
	        if(xueshengService.count(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()))>0) {
	            return R.error("学号已存在");
	        }
	        //ValidatorUtils.validateEntity(xuesheng);
	        //验证账号唯一性，否则返回错误信息
	        StudentEntity u = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", xuesheng.getStudentNo()));
	        if(u!=null) {
	            return R.error("用户已存在");
	        }
	    	xuesheng.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
			xuesheng.setId(new Date().getTime());
	        xueshengService.save(xuesheng);
	        return R.ok().put("data",xuesheng.getId());
	    }



	     /**
	     * 获取用户密保
	     */
	    @RequestMapping("/security")
	    @IgnoreAuth
	    public R security(@RequestParam String username){
	        StudentEntity xuesheng = xueshengService.getOne(new QueryWrapper<StudentEntity>().eq("student_no", username));
	        return R.ok().put("data", xuesheng);
	    }


	    /**
	     * 修改
	     */
	    @RequestMapping("/update")
	    @Transactional
	    @IgnoreAuth
	    public R update(@RequestBody StudentEntity xuesheng, HttpServletRequest request){
	        //ValidatorUtils.validateEntity(xuesheng);
	        //验证字段唯一性，否则返回错误信息
	        if(xueshengService.count(new QueryWrapper<StudentEntity>().ne("id", xuesheng.getId()).eq("student_no", xuesheng.getStudentNo()))>0) {
	            return R.error("学号已存在");
	        }
	        //全部更新
	        xueshengService.updateById(xuesheng);
	        if(null!=xuesheng.getStudentNo())
	        {
	            // 修改token
	            TokenEntity tokenEntity = new TokenEntity();
	            tokenEntity.setUsername(xuesheng.getStudentNo());
	            tokenService.update(tokenEntity, new UpdateWrapper<TokenEntity>().eq("user_id", xuesheng.getId()));
	        }
	        return R.ok();
	    }





	    /**
	     * 删除（级联清理成绩、综合排名、申请、异议等相关数据）
	     */
	    @RequestMapping("/delete")
	    @SysLog("删除学生")
	    @Transactional(rollbackFor = Exception.class)
	    public R delete(@RequestBody Long[] ids){
	        xueshengService.removeWithRelatedData(Arrays.asList(ids));
	        return R.ok();
	    }





	    // hasAlipay:否




}

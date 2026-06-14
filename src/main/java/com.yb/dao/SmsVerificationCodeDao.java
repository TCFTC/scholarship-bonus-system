package com.yb.dao;

import com.yb.entity.SmsVerificationCodeEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.apache.ibatis.annotations.Param;
import com.yb.entity.vo.SmsVerificationCodeVO;
import com.yb.entity.view.SmsVerificationCodeView;


/**
 * 短信验证码
 * 
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface SmsVerificationCodeDao extends BaseMapper<SmsVerificationCodeEntity> {
	
	List<SmsVerificationCodeVO> selectListVO(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);
	
	SmsVerificationCodeVO selectVO(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);
	
	List<SmsVerificationCodeView> selectListView(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);

	List<SmsVerificationCodeView> selectListView(Page page,@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);

	
	SmsVerificationCodeView selectView(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);
	

}

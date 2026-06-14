package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.SmsVerificationCodeEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.SmsVerificationCodeVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.SmsVerificationCodeView;


/**
 * 短信验证码
 *
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
public interface SmsVerificationCodeService extends IService<SmsVerificationCodeEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<SmsVerificationCodeVO> selectListVO(QueryWrapper<SmsVerificationCodeEntity> wrapper);
   	
   	SmsVerificationCodeVO selectVO(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);
   	
   	List<SmsVerificationCodeView> selectListView(QueryWrapper<SmsVerificationCodeEntity> wrapper);
   	
   	SmsVerificationCodeView selectView(@Param("ew") QueryWrapper<SmsVerificationCodeEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,QueryWrapper<SmsVerificationCodeEntity> wrapper);

   	

}


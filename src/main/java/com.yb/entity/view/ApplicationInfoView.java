package com.yb.entity.view;

import com.yb.entity.ApplicationInfoEntity;

import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import java.io.Serializable;
import com.yb.utils.EncryptUtil;
 

/**
 * 申请信息
 * 后端返回视图实体辅助类   
 * （通常后端关联的表或者自定义的字段需要返回使用）
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
@TableName("application_info")
public class ApplicationInfoView  extends ApplicationInfoEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public ApplicationInfoView(){
	}
 
 	public ApplicationInfoView(ApplicationInfoEntity shenqingxinxiEntity){
 	try {
			BeanUtils.copyProperties(shenqingxinxiEntity,this);
		} catch (BeansException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
	}


}

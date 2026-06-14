package com.yb.entity.view;

import com.yb.entity.BusinessInfoEntity;

import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import java.io.Serializable;
import com.yb.utils.EncryptUtil;
 

/**
 * 业务信息
 * 后端返回视图实体辅助类   
 * （通常后端关联的表或者自定义的字段需要返回使用）
 * @author 
 * @email 
 * @date 2025-11-26 21:40:32
 */
@TableName("business_info")
public class BusinessInfoView  extends BusinessInfoEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public BusinessInfoView(){
	}
 
 	public BusinessInfoView(BusinessInfoEntity yewuxinxiEntity){
 	try {
			BeanUtils.copyProperties(yewuxinxiEntity,this);
		} catch (BeansException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
	}


}

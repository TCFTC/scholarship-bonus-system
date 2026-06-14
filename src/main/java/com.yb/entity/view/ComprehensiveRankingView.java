package com.yb.entity.view;

import com.yb.entity.ComprehensiveRankingEntity;

import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import java.io.Serializable;
import com.yb.utils.EncryptUtil;
 

/**
 * 综合排名
 * 后端返回视图实体辅助类   
 * （通常后端关联的表或者自定义的字段需要返回使用）
 * @author 
 * @email 
 * @date 2025-11-26 21:40:31
 */
@TableName("comprehensive_ranking")
public class ComprehensiveRankingView  extends ComprehensiveRankingEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public ComprehensiveRankingView(){
	}
 
 	public ComprehensiveRankingView(ComprehensiveRankingEntity zonghepaimingEntity){
 	try {
			BeanUtils.copyProperties(zonghepaimingEntity,this);
		} catch (BeansException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
	}


}

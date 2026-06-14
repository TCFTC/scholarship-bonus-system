package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.SmsVerificationCodeDao;
import com.yb.entity.SmsVerificationCodeEntity;
import com.yb.service.SmsVerificationCodeService;
import com.yb.entity.vo.SmsVerificationCodeVO;
import com.yb.entity.view.SmsVerificationCodeView;

@Service("smsregistercodeService")
public class SmsVerificationCodeServiceImpl extends ServiceImpl<SmsVerificationCodeDao, SmsVerificationCodeEntity> implements SmsVerificationCodeService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<SmsVerificationCodeEntity> page = baseMapper.selectPage(new Query<SmsVerificationCodeEntity>(params).getPage(),new QueryWrapper<SmsVerificationCodeEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<SmsVerificationCodeEntity> wrapper) {
        Page<SmsVerificationCodeEntity> page = baseMapper.selectPage(new Query<SmsVerificationCodeEntity>(params).getPage(),wrapper);
        Page<SmsVerificationCodeView> pageVo = (Page<SmsVerificationCodeView>)page.convert(SmsVerificationCodeView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<SmsVerificationCodeVO> selectListVO(QueryWrapper<SmsVerificationCodeEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public SmsVerificationCodeVO selectVO(QueryWrapper<SmsVerificationCodeEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<SmsVerificationCodeView> selectListView(QueryWrapper<SmsVerificationCodeEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public SmsVerificationCodeView selectView(QueryWrapper<SmsVerificationCodeEntity> wrapper) {
        SmsVerificationCodeEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new SmsVerificationCodeView(entity);
        } else {
            return null;
        }
	}


}

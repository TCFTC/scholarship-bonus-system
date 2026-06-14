package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.BusinessInfoDao;
import com.yb.entity.BusinessInfoEntity;
import com.yb.service.BusinessInfoService;
import com.yb.entity.vo.BusinessInfoVO;
import com.yb.entity.view.BusinessInfoView;

@Service("yewuxinxiService")
public class BusinessInfoServiceImpl extends ServiceImpl<BusinessInfoDao, BusinessInfoEntity> implements BusinessInfoService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<BusinessInfoEntity> page = baseMapper.selectPage(new Query<BusinessInfoEntity>(params).getPage(),new QueryWrapper<BusinessInfoEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<BusinessInfoEntity> wrapper) {
        Page<BusinessInfoEntity> page = baseMapper.selectPage(new Query<BusinessInfoEntity>(params).getPage(),wrapper);
        Page<BusinessInfoView> pageVo = (Page<BusinessInfoView>)page.convert(BusinessInfoView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<BusinessInfoVO> selectListVO(QueryWrapper<BusinessInfoEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public BusinessInfoVO selectVO(QueryWrapper<BusinessInfoEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<BusinessInfoView> selectListView(QueryWrapper<BusinessInfoEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public BusinessInfoView selectView(QueryWrapper<BusinessInfoEntity> wrapper) {
        BusinessInfoEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new BusinessInfoView(entity);
        } else {
            return null;
        }
	}


}

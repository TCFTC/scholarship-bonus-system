package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.ApplicationInfoDao;
import com.yb.entity.ApplicationInfoEntity;
import com.yb.service.ApplicationInfoService;
import com.yb.entity.vo.ApplicationInfoVO;
import com.yb.entity.view.ApplicationInfoView;

@Service("shenqingxinxiService")
public class ApplicationInfoServiceImpl extends ServiceImpl<ApplicationInfoDao, ApplicationInfoEntity> implements ApplicationInfoService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ApplicationInfoEntity> page = baseMapper.selectPage(new Query<ApplicationInfoEntity>(params).getPage(),new QueryWrapper<ApplicationInfoEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ApplicationInfoEntity> wrapper) {
        Page<ApplicationInfoEntity> page = baseMapper.selectPage(new Query<ApplicationInfoEntity>(params).getPage(),wrapper);
        Page<ApplicationInfoView> pageVo = (Page<ApplicationInfoView>)page.convert(ApplicationInfoView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<ApplicationInfoVO> selectListVO(QueryWrapper<ApplicationInfoEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public ApplicationInfoVO selectVO(QueryWrapper<ApplicationInfoEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<ApplicationInfoView> selectListView(QueryWrapper<ApplicationInfoEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public ApplicationInfoView selectView(QueryWrapper<ApplicationInfoEntity> wrapper) {
        ApplicationInfoEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new ApplicationInfoView(entity);
        } else {
            return null;
        }
	}

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, QueryWrapper<ApplicationInfoEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, QueryWrapper<ApplicationInfoEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, QueryWrapper<ApplicationInfoEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }




}

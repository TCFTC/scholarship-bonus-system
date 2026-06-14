package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.DepartmentInfoDao;
import com.yb.entity.DepartmentInfoEntity;
import com.yb.service.DepartmentInfoService;
import com.yb.entity.vo.DepartmentInfoVO;
import com.yb.entity.view.DepartmentInfoView;

@Service("yuanxixinxiService")
public class DepartmentInfoServiceImpl extends ServiceImpl<DepartmentInfoDao, DepartmentInfoEntity> implements DepartmentInfoService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<DepartmentInfoEntity> page = baseMapper.selectPage(new Query<DepartmentInfoEntity>(params).getPage(),new QueryWrapper<DepartmentInfoEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<DepartmentInfoEntity> wrapper) {
        Page<DepartmentInfoEntity> page = baseMapper.selectPage(new Query<DepartmentInfoEntity>(params).getPage(),wrapper);
        Page<DepartmentInfoView> pageVo = (Page<DepartmentInfoView>)page.convert(DepartmentInfoView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<DepartmentInfoVO> selectListVO(QueryWrapper<DepartmentInfoEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public DepartmentInfoVO selectVO(QueryWrapper<DepartmentInfoEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<DepartmentInfoView> selectListView(QueryWrapper<DepartmentInfoEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public DepartmentInfoView selectView(QueryWrapper<DepartmentInfoEntity> wrapper) {
        DepartmentInfoEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new DepartmentInfoView(entity);
        } else {
            return null;
        }
	}


}

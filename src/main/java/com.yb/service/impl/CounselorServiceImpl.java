package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.CounselorDao;
import com.yb.entity.CounselorEntity;
import com.yb.service.CounselorService;
import com.yb.entity.vo.CounselorVO;
import com.yb.entity.view.CounselorView;

@Service("fudaoyuanService")
public class CounselorServiceImpl extends ServiceImpl<CounselorDao, CounselorEntity> implements CounselorService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<CounselorEntity> page = baseMapper.selectPage(new Query<CounselorEntity>(params).getPage(),new QueryWrapper<CounselorEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<CounselorEntity> wrapper) {
        Page<CounselorEntity> page = baseMapper.selectPage(new Query<CounselorEntity>(params).getPage(),wrapper);
        Page<CounselorView> pageVo = (Page<CounselorView>)page.convert(CounselorView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<CounselorVO> selectListVO(QueryWrapper<CounselorEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public CounselorVO selectVO(QueryWrapper<CounselorEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<CounselorView> selectListView(QueryWrapper<CounselorEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public CounselorView selectView(QueryWrapper<CounselorEntity> wrapper) {
        CounselorEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new CounselorView(entity);
        } else {
            return null;
        }
	}


}

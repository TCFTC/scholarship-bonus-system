package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;


import com.yb.dao.VoteInfoDao;
import com.yb.entity.VoteInfoEntity;
import com.yb.service.VoteInfoService;
import com.yb.entity.vo.VoteInfoVO;
import com.yb.entity.view.VoteInfoView;

@Service("toupiaoxinxiService")
public class VoteInfoServiceImpl extends ServiceImpl<VoteInfoDao, VoteInfoEntity> implements VoteInfoService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<VoteInfoEntity> page = baseMapper.selectPage(new Query<VoteInfoEntity>(params).getPage(),new QueryWrapper<VoteInfoEntity>());
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<VoteInfoEntity> wrapper) {
        Page<VoteInfoEntity> page = baseMapper.selectPage(new Query<VoteInfoEntity>(params).getPage(),wrapper);
        Page<VoteInfoView> pageVo = (Page<VoteInfoView>)page.convert(VoteInfoView::new);
        return new PageUtils(pageVo);
 	}

    
    @Override
	public List<VoteInfoVO> selectListVO(QueryWrapper<VoteInfoEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public VoteInfoVO selectVO(QueryWrapper<VoteInfoEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<VoteInfoView> selectListView(QueryWrapper<VoteInfoEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public VoteInfoView selectView(QueryWrapper<VoteInfoEntity> wrapper) {
        VoteInfoEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) {
            return new VoteInfoView(entity);
        } else {
            return null;
        }
	}


}

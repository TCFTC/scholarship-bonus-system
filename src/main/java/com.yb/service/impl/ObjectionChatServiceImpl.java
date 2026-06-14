package com.yb.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import com.yb.dao.ObjectionChatDao;
import com.yb.entity.ObjectionChatEntity;
import com.yb.service.ObjectionChatService;
import com.yb.entity.vo.ObjectionChatVO;
import com.yb.entity.view.ObjectionChatView;

@Service("objectionChatService")
public class ObjectionChatServiceImpl extends ServiceImpl<ObjectionChatDao, ObjectionChatEntity> implements ObjectionChatService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<ObjectionChatEntity> page = baseMapper.selectPage(new Query<ObjectionChatEntity>(params).getPage(), new QueryWrapper<>());
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ObjectionChatEntity> wrapper) {
        Page<ObjectionChatEntity> page = baseMapper.selectPage(new Query<ObjectionChatEntity>(params).getPage(), wrapper);
        Page<ObjectionChatView> pageVo = (Page<ObjectionChatView>) page.convert(ObjectionChatView::new);
        return new PageUtils(pageVo);
    }

    @Override
    public List<ObjectionChatVO> selectListVO(QueryWrapper<ObjectionChatEntity> wrapper) {
        return baseMapper.selectListVO(wrapper);
    }

    @Override
    public ObjectionChatVO selectVO(QueryWrapper<ObjectionChatEntity> wrapper) {
        return baseMapper.selectVO(wrapper);
    }

    @Override
    public List<ObjectionChatView> selectListView(QueryWrapper<ObjectionChatEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public ObjectionChatView selectView(QueryWrapper<ObjectionChatEntity> wrapper) {
        ObjectionChatEntity entity = baseMapper.selectOne(wrapper);
        if (null != entity) return new ObjectionChatView(entity);
        return null;
    }
}

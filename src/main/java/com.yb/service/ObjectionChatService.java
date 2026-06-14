package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.utils.PageUtils;
import com.yb.entity.ObjectionChatEntity;
import java.util.List;
import java.util.Map;
import com.yb.entity.vo.ObjectionChatVO;
import org.apache.ibatis.annotations.Param;
import com.yb.entity.view.ObjectionChatView;

public interface ObjectionChatService extends IService<ObjectionChatEntity> {
    PageUtils queryPage(Map<String, Object> params);
    List<ObjectionChatVO> selectListVO(QueryWrapper<ObjectionChatEntity> wrapper);
    ObjectionChatVO selectVO(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    List<ObjectionChatView> selectListView(QueryWrapper<ObjectionChatEntity> wrapper);
    ObjectionChatView selectView(@Param("ew") QueryWrapper<ObjectionChatEntity> wrapper);
    PageUtils queryPage(Map<String, Object> params, QueryWrapper<ObjectionChatEntity> wrapper);
}

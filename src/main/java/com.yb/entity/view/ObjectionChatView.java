package com.yb.entity.view;

import com.yb.entity.ObjectionChatEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import java.io.Serializable;

@TableName("objection_chat")
public class ObjectionChatView extends ObjectionChatEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public ObjectionChatView() {}

    public ObjectionChatView(ObjectionChatEntity entity) {
        try { BeanUtils.copyProperties(entity, this); }
        catch (BeansException e) { e.printStackTrace(); }
    }
}

package com.yb.controller;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.annotation.IgnoreAuth;
import com.yb.annotation.SysLog;
import com.yb.entity.ApplicationMessage;
import com.yb.entity.ObjectionChatEntity;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.service.ObjectionChatService;
import com.yb.service.ObjectionInfoService;
import com.yb.utils.*;
import com.yb.websocket.NotificationWebSocketHandler;

@RestController
@RequestMapping("/objectionChat")
public class ObjectionChatController extends BaseController<ObjectionChatEntity, ObjectionChatService> {

    @Autowired
    private ObjectionChatService objectionChatService;
    @Autowired
    private ObjectionInfoService objectionInfoService;
    @Autowired
    private ApplicationMessageProducer messageProducer;

    @Override
    protected String getTableName() {
        return "objection_chat";
    }

    @Override
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, ObjectionChatEntity entity,
            HttpServletRequest request) {
        QueryWrapper<ObjectionChatEntity> ew = new QueryWrapper<>();
        ew.orderByDesc("send_time");
        PageUtils page = objectionChatService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, ObjectionChatEntity entity,
            HttpServletRequest request) {
        QueryWrapper<ObjectionChatEntity> ew = new QueryWrapper<>();
        PageUtils page = objectionChatService.queryPage(params,
                MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        Map<String, String> deSens = new HashMap<>();
        DeSensUtil.desensitize(page, deSens);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(ObjectionChatEntity entity) {
        QueryWrapper<ObjectionChatEntity> ew = new QueryWrapper<>();
        ew.allEq(MPUtil.allEQMapPre(entity, "objection_chat"));
        ew.orderByDesc("send_time");
        return R.ok().put("data", objectionChatService.selectListView(ew));
    }

    /**
     * 发送聊天消息
     */
    @RequestMapping("/sendMessage")
    @SysLog("发送异议申诉消息")
    public R sendMessage(@RequestBody ObjectionChatEntity chat, HttpServletRequest request) {
        String role = request.getSession().getAttribute("role") != null
                ? request.getSession().getAttribute("role").toString() : "";
        String username = request.getSession().getAttribute("username") != null
                ? request.getSession().getAttribute("username").toString() : "";

        chat.setSenderRole(role);
        chat.setSenderName(username);
        chat.setSendTime(new Date());
        objectionChatService.save(chat);

        // 通过RabbitMQ实时推送消息
        ApplicationMessage msg = new ApplicationMessage(
                chat.getObjectionId(),
                chat.getSenderName(),
                "",
                "",
                0.0,
                chat.getMessage(),
                "OBJECTION_CHAT"
        );
        messageProducer.sendToCounselor(msg);

        pushObjectionChatWs(chat);

        return R.ok("发送成功").put("data", chat);
    }

    private void pushObjectionChatWs(ObjectionChatEntity chat) {
        if (chat.getObjectionId() == null) {
            return;
        }
        ObjectionInfoEntity objection = objectionInfoService.getById(chat.getObjectionId());
        java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
        wsMsg.put("type", "OBJECTION_CHAT");
        wsMsg.put("objectionId", chat.getObjectionId());
        wsMsg.put("data", chat);
        wsMsg.put("timestamp", System.currentTimeMillis());
        if (objection != null) {
            if (objection.getCounselorAccount() != null && !objection.getCounselorAccount().isEmpty()) {
                NotificationWebSocketHandler.sendToUser("counselor", objection.getCounselorAccount(), wsMsg);
            }
            if (objection.getStudentNo() != null && !objection.getStudentNo().isEmpty()) {
                NotificationWebSocketHandler.sendToUser("student", objection.getStudentNo(), wsMsg);
            }
        }
    }

    /**
     * 获取指定异议的聊天记录
     */
    @RequestMapping("/chatHistory/{objectionId}")
    public R chatHistory(@PathVariable Long objectionId) {
        List<ObjectionChatEntity> history = objectionChatService.list(
                new QueryWrapper<ObjectionChatEntity>()
                        .eq("objection_id", objectionId)
                        .orderByAsc("send_time"));
        return R.ok().put("data", history);
    }
}

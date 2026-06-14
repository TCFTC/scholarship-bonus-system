package com.yb.job;

import com.yb.entity.SystemnoticeEntity;
import com.yb.service.SystemnoticeService;
import com.yb.utils.ApplicationMessageProducer;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 定时任务写入系统通知并推送 WebSocket
 */
@Component
public class JobNoticeHelper {

    private final SystemnoticeService systemnoticeService;
    private final ApplicationMessageProducer messageProducer;

    public JobNoticeHelper(SystemnoticeService systemnoticeService,
                           ApplicationMessageProducer messageProducer) {
        this.systemnoticeService = systemnoticeService;
        this.messageProducer = messageProducer;
    }

    public void publish(String targetRole, String targetUserId, String title, String content) {
        SystemnoticeEntity notice = new SystemnoticeEntity();
        notice.setTargetRole(StringUtils.defaultIfBlank(targetRole, "all"));
        notice.setTargetUserId(targetUserId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setStatus("active");
        notice.setIsRead(0);
        notice.setAddTime(new Date());
        notice.setPublishDate(new Date());
        systemnoticeService.save(notice);

        if (StringUtils.isNotBlank(targetUserId)) {
            messageProducer.sendSystemNoticeToUser(notice.getTargetRole(), targetUserId, title, content);
        } else {
            messageProducer.sendSystemNotice(notice.getTargetRole(), title, content);
        }
    }
}

package com.yb.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yb.config.RabbitMQConfig;
import com.yb.entity.ApplicationMessage;
import com.yb.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationMessageProducer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendToCounselor(ApplicationMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_APPLICATION,
                    RabbitMQConfig.ROUTING_KEY_STUDENT_TO_COUNSELOR,
                    objectMapper.writeValueAsString(message)
            );
            logger.info("学生申请消息已发送到辅导员队列: {}", message.toString());
            // 同时推送WebSocket通知
            NotificationWebSocketHandler.notifyNewRecord("counselor",
                    message.getApplicationName() != null ? message.getApplicationName() : "申请",
                    message.getStudentName() != null ? message.getStudentName() : "");
        } catch (Exception e) {
            logger.error("发送消息到辅导员队列失败", e);
        }
    }

    public void sendToAcademic(ApplicationMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_APPLICATION,
                    RabbitMQConfig.ROUTING_KEY_COUNSELOR_TO_ACADEMIC,
                    objectMapper.writeValueAsString(message)
            );
            logger.info("辅导员审核消息已发送到教务处队列: {}", message.toString());
            // 同时推送WebSocket通知
            NotificationWebSocketHandler.notifyNewRecord("academic_affairs",
                    message.getApplicationName() != null ? message.getApplicationName() : "审核",
                    message.getStudentName() != null ? message.getStudentName() : "");
        } catch (Exception e) {
            logger.error("发送消息到教务处队列失败", e);
        }
    }

    /**
     * 发送终审通知给学生（WebSocket定向推送给该学生）
     */
    public void sendToStudent(ApplicationMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_APPLICATION,
                    RabbitMQConfig.ROUTING_KEY_FINAL_AUDIT_TO_STUDENT,
                    objectMapper.writeValueAsString(message)
            );
            logger.info("终审通知已发送到学生队列: {}", message.toString());
            // WebSocket定向推送给该学生（而非所有学生）
            if (message.getStudentNumber() != null && !message.getStudentNumber().isEmpty()) {
                java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
                wsMsg.put("type", "FINAL_AUDIT_TO_STUDENT");
                wsMsg.put("table", message.getApplicationName() != null ? message.getApplicationName() : "审核结果");
                wsMsg.put("title", message.getStudentName() != null ? message.getStudentName() : "");
                wsMsg.put("message", message.getMessage() != null ? message.getMessage() : "");
                wsMsg.put("timestamp", System.currentTimeMillis());
                NotificationWebSocketHandler.sendToUser("student", message.getStudentNumber(), wsMsg);
            }
        } catch (Exception e) {
            logger.error("发送消息到学生队列失败", e);
        }
    }

    /**
     * 发送辅导员审核结果通知给学生（WebSocket定向推送）
     */
    public void sendCounselorReviewToStudent(ApplicationMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_APPLICATION,
                    RabbitMQConfig.ROUTING_KEY_COUNSELOR_REVIEW_TO_STUDENT,
                    objectMapper.writeValueAsString(message)
            );
            logger.info("辅导员审核结果已发送到学生队列: {}", message.toString());
            sendStudentWsNotify(message, "COUNSELOR_REVIEW_TO_STUDENT");
        } catch (Exception e) {
            logger.error("发送辅导员审核结果到学生队列失败", e);
        }
    }

    /**
     * 发送教务审核结果通知给学生（WebSocket定向推送）
     */
    public void sendAcademicReviewToStudent(ApplicationMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_APPLICATION,
                    RabbitMQConfig.ROUTING_KEY_ACADEMIC_REVIEW_TO_STUDENT,
                    objectMapper.writeValueAsString(message)
            );
            logger.info("教务审核结果已发送到学生队列: {}", message.toString());
            sendStudentWsNotify(message, "ACADEMIC_REVIEW_TO_STUDENT");
        } catch (Exception e) {
            logger.error("发送教务审核结果到学生队列失败", e);
        }
    }

    private void sendStudentWsNotify(ApplicationMessage message, String type) {
        if (message.getStudentNumber() != null && !message.getStudentNumber().isEmpty()) {
            java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
            wsMsg.put("type", type);
            wsMsg.put("table", message.getApplicationName() != null ? message.getApplicationName() : "");
            wsMsg.put("title", message.getStudentName() != null ? message.getStudentName() : "");
            wsMsg.put("content", message.getMessage() != null ? message.getMessage() : "");
            wsMsg.put("timestamp", System.currentTimeMillis());
            NotificationWebSocketHandler.sendToUser("student", message.getStudentNumber(), wsMsg);
        }
    }

    /**
     * 发送系统通知并推送WebSocket
     */
    public void sendSystemNotice(String role, String type, String content) {
        ApplicationMessage msg = new ApplicationMessage();
        msg.setType(type);
        msg.setContent(content);
        // 推送到WebSocket
        java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
        wsMsg.put("type", type);
        wsMsg.put("content", content);
        wsMsg.put("timestamp", System.currentTimeMillis());
        if ("all".equals(role)) {
            NotificationWebSocketHandler.broadcast(wsMsg);
        } else {
            NotificationWebSocketHandler.sendToRole(role, wsMsg);
        }
        logger.info("系统通知已发送: role={}, type={}", role, type);
    }

    /**
     * 发送系统通知给特定用户
     */
    public void sendSystemNoticeToUser(String role, String userId, String type, String content) {
        java.util.Map<String, Object> wsMsg = new java.util.HashMap<>();
        wsMsg.put("type", type);
        wsMsg.put("content", content);
        wsMsg.put("timestamp", System.currentTimeMillis());
        NotificationWebSocketHandler.sendToUser(role, userId, wsMsg);
        logger.info("系统通知已发送: role={}, userId={}, type={}", role, userId, type);
    }
}

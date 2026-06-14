package com.yb.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.yb.entity.ApplicationMessage;
import com.yb.entity.CounselorEntity;
import com.yb.enums.AuditStatus;
import com.yb.service.CounselorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ApplicationMessageConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger logger = LoggerFactory.getLogger(ApplicationMessageConsumer.class);

    @Autowired
    private CounselorService fudaoyuanService;

    @Autowired
    private com.yb.service.AcademicAffairsService jiaowuService;

    @Autowired
    private com.yb.service.ApplicationInfoService shenqingxinxiService;

    @Autowired
    private EmailUtil emailUtil;

    @RabbitListener(queues = "queue.student.to.counselor")
    public void receiveFromStudent(Message message, Channel channel) throws IOException {
        try {
            ApplicationMessage applicationMessage = objectMapper.readValue(message.getBody(), ApplicationMessage.class);
            logger.info("辅导员收到学生申请消息: {}", applicationMessage.toString());

            processStudentApplication(applicationMessage);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("处理学生申请消息失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = "queue.counselor.to.academic")
    public void receiveFromCounselor(Message message, Channel channel) throws IOException {
        try {
            ApplicationMessage applicationMessage = objectMapper.readValue(message.getBody(), ApplicationMessage.class);
            logger.info("教务处收到辅导员审核消息: {}", applicationMessage.toString());

            processCounselorReview(applicationMessage);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("处理辅导员审核消息失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    private void processStudentApplication(ApplicationMessage message) {
        logger.info("处理学生[{}]的申请[{}]", message.getStudentName(), message.getApplicationName());

        try {
            String subject = "【奖助学金管理系统】新的申请通知";
            String content = buildStudentApplicationEmail(
                    message.getStudentName(),
                    message.getStudentNumber(),
                    message.getApplicationName(),
                    message.getAmount(),
                    message.getMessage());

            // 优先使用表单填写的辅导员邮箱
            String counselorEmail = message.getCounselorEmail();
            if (counselorEmail != null && !counselorEmail.isEmpty()) {
                emailUtil.sendHtmlEmail(counselorEmail, subject, content);
                return;
            }

            // 回退：发送给所有辅导员(去重)
            java.util.List<CounselorEntity> counselors = fudaoyuanService.list();
            if (counselors != null && !counselors.isEmpty()) {
                java.util.Set<String> sent = new java.util.HashSet<>();
                for (CounselorEntity counselor : counselors) {
                    String email = counselor.getEmail();
                    if (email != null && !email.isEmpty() && sent.add(email)) {
                        emailUtil.sendHtmlEmail(email, subject, content);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("发送邮件通知失败", e);
        }
    }

    private static final String DEFAULT_ACADEMIC_EMAIL = "1603667366@qq.com";

    private void processCounselorReview(ApplicationMessage message) {
        logger.info("处理学生[{}]的申请[{}]的辅导员审核结果", message.getStudentName(), message.getApplicationName());

        // 辅导员审核通过后通知教务处
        try {
            String subject = "【奖助学金管理系统】辅导员审核通过通知";
            String content = buildCounselorReviewEmail(
                    message.getStudentName(),
                    message.getStudentNumber(),
                    message.getApplicationName(),
                    message.getAmount());

            java.util.List<com.yb.entity.AcademicAffairsEntity> academics = jiaowuService.list();
            boolean sent = false;
            if (academics != null && !academics.isEmpty()) {
                for (com.yb.entity.AcademicAffairsEntity academic : academics) {
                    String email = academic.getEmail();
                    if (email != null && !email.isEmpty()) {
                        emailUtil.sendHtmlEmail(email, subject, content);
                        sent = true;
                    }
                }
            }
            if (!sent) {
                emailUtil.sendHtmlEmail(DEFAULT_ACADEMIC_EMAIL, subject, content);
            }
        } catch (Exception e) {
            logger.error("发送邮件通知教务处失败", e);
        }
    }

    private String buildStudentApplicationEmail(String studentName, String studentNumber,
                                                  String appName, Double amount, String msg) {
        return "<html><body>" +
                "<h3>奖助学金管理系统 - 新申请通知</h3>" +
                "<p>您好，有学生提交了新的奖助学金申请，详情如下：</p>" +
                "<table border='1' cellpadding='5' cellspacing='0'>" +
                "<tr><td><b>学生姓名</b></td><td>" + (studentName != null ? studentName : "") + "</td></tr>" +
                "<tr><td><b>学号</b></td><td>" + (studentNumber != null ? studentNumber : "") + "</td></tr>" +
                "<tr><td><b>申请项目</b></td><td>" + (appName != null ? appName : "") + "</td></tr>" +
                "<tr><td><b>申请金额</b></td><td>" + (amount != null ? amount + " 元" : "") + "</td></tr>" +
                "<tr><td><b>备注</b></td><td>" + (msg != null ? msg : "") + "</td></tr>" +
                "</table>" +
                "<p>请及时登录系统进行审核处理。</p>" +
                "<p><small>此邮件由系统自动发送，请勿回复。</small></p>" +
                "</body></html>";
    }

    @RabbitListener(queues = "queue.counselor.review.to.student")
    public void receiveCounselorReview(Message message, Channel channel) throws IOException {
        try {
            ApplicationMessage applicationMessage = objectMapper.readValue(message.getBody(), ApplicationMessage.class);
            logger.info("学生收到辅导员审核结果通知: {}", applicationMessage.toString());

            processCounselorReviewNotification(applicationMessage);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("处理辅导员审核结果通知失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    private void processCounselorReviewNotification(ApplicationMessage message) {
        logger.info("处理辅导员审核结果通知 - 学生[{}]的申请[{}]", message.getStudentName(), message.getApplicationName());

        try {
            com.yb.entity.ApplicationInfoEntity app = shenqingxinxiService.getById(message.getApplicationId());
            if (app != null && app.getStudentEmail() != null && !app.getStudentEmail().isEmpty()) {
                String subject = "【奖助学金管理系统】辅导员审核结果通知";
                String content = buildCounselorReviewResultEmail(
                        message.getStudentName(),
                        message.getStudentNumber(),
                        message.getApplicationName(),
                        message.getAmount(),
                        message.getResult(),
                        message.getMessage());
                emailUtil.sendHtmlEmail(app.getStudentEmail(), subject, content);
            } else {
                logger.warn("未找到学生邮箱，跳过辅导员审核结果邮件通知: applicationId={}", message.getApplicationId());
            }
        } catch (Exception e) {
            logger.error("发送辅导员审核结果邮件通知失败: applicationId={}", message.getApplicationId(), e);
        }
    }

    private String buildCounselorReviewResultEmail(String studentName, String studentNumber,
                                                    String appName, Double amount, String result, String opinion) {
        boolean passed = "通过".equals(result);
        return "<html><body>" +
                "<h3>奖助学金管理系统 - 辅导员审核结果通知</h3>" +
                "<p>" + (studentName != null ? studentName : "同学") + "，您好！</p>" +
                "<p>您申请的奖助学金项目已有辅导员审核结果，详情如下：</p>" +
                "<table border='1' cellpadding='5' cellspacing='0'>" +
                "<tr><td><b>学生姓名</b></td><td>" + (studentName != null ? studentName : "") + "</td></tr>" +
                "<tr><td><b>学号</b></td><td>" + (studentNumber != null ? studentNumber : "") + "</td></tr>" +
                "<tr><td><b>申请项目</b></td><td>" + (appName != null ? appName : "") + "</td></tr>" +
                "<tr><td><b>申请金额</b></td><td>" + (amount != null ? amount + " 元" : "") + "</td></tr>" +
                "<tr><td><b>审核结果</b></td><td style='color:" + (passed ? "green" : "red") + ";font-weight:bold'>" + (passed ? "初审通过" : "未通过") + "</td></tr>" +
                "<tr><td><b>审核意见</b></td><td>" + (opinion != null ? opinion : "") + "</td></tr>" +
                "</table>" +
                (passed
                    ? "<p>您的申请已通过辅导员初审，将提交教务处进行终审，请耐心等待。</p>"
                    : "<p>很遗憾，您的申请未通过辅导员审核。如有疑问，请根据审核意见补充材料后重新提交申请。</p>") +
                "<p><small>此邮件由系统自动发送，请勿回复。</small></p>" +
                "</body></html>";
    }

    @RabbitListener(queues = "queue.academic.review.to.student")
    public void receiveAcademicReview(Message message, Channel channel) throws IOException {
        try {
            ApplicationMessage applicationMessage = objectMapper.readValue(message.getBody(), ApplicationMessage.class);
            logger.info("学生收到教务审核结果通知: {}", applicationMessage.toString());

            processAcademicReviewNotification(applicationMessage);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("处理教务审核结果通知失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    private void processAcademicReviewNotification(ApplicationMessage message) {
        logger.info("处理教务审核结果通知 - 学生[{}]的申请[{}]", message.getStudentName(), message.getApplicationName());

        try {
            com.yb.entity.ApplicationInfoEntity app = shenqingxinxiService.getById(message.getApplicationId());
            if (app != null && app.getStudentEmail() != null && !app.getStudentEmail().isEmpty()) {
                String subject = "【奖助学金管理系统】教务人员审核通知 - 终审"
                        + ("通过".equals(message.getResult()) ? "通过" : "未通过");
                String content = buildAcademicReviewResultEmail(
                        message.getStudentName(),
                        message.getStudentNumber(),
                        message.getApplicationName(),
                        message.getAmount(),
                        message.getResult(),
                        message.getMessage());
                emailUtil.sendHtmlEmail(app.getStudentEmail(), subject, content);
            } else {
                logger.warn("未找到学生邮箱，跳过教务审核结果邮件通知: applicationId={}", message.getApplicationId());
            }
        } catch (Exception e) {
            logger.error("发送教务审核结果邮件通知失败: applicationId={}", message.getApplicationId(), e);
        }
    }

    private String buildAcademicReviewResultEmail(String studentName, String studentNumber,
                                                   String appName, Double amount, String result, String opinion) {
        boolean passed = "通过".equals(result);
        return "<html><body>" +
                "<h3>奖助学金管理系统 - 教务人员审核通知</h3>" +
                "<p>" + (studentName != null ? studentName : "同学") + "，您好！</p>" +
                "<p>您申请的奖助学金项目已有教务终审结果，详情如下：</p>" +
                "<table border='1' cellpadding='5' cellspacing='0'>" +
                "<tr><td><b>学生姓名</b></td><td>" + (studentName != null ? studentName : "") + "</td></tr>" +
                "<tr><td><b>学号</b></td><td>" + (studentNumber != null ? studentNumber : "") + "</td></tr>" +
                "<tr><td><b>申请项目</b></td><td>" + (appName != null ? appName : "") + "</td></tr>" +
                "<tr><td><b>申请金额</b></td><td>" + (amount != null ? amount + " 元" : "") + "</td></tr>" +
                "<tr><td><b>终审结果</b></td><td style='color:" + (passed ? "green" : "red") + ";font-weight:bold'>"
                + (passed ? "终审通过" : "终审未通过") + "</td></tr>" +
                "<tr><td><b>审核意见</b></td><td>" + (opinion != null ? opinion : "") + "</td></tr>" +
                "</table>" +
                (passed
                    ? "<p>恭喜！您的申请已通过教务终审，奖学金将按规定发放，请留意查收。</p>"
                    : "<p>很遗憾，您的申请未通过教务终审。如有疑问，请联系教务人员咨询详情。</p>") +
                "<p><small>此邮件由系统自动发送，请勿回复。</small></p>" +
                "</body></html>";
    }

    @RabbitListener(queues = "queue.final.audit.to.student")
    public void receiveFinalAudit(Message message, Channel channel) throws IOException {
        try {
            ApplicationMessage applicationMessage = objectMapper.readValue(message.getBody(), ApplicationMessage.class);
            logger.info("学生收到终审通知: {}", applicationMessage.toString());

            processFinalAuditNotification(applicationMessage);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            logger.error("处理终审通知失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    private void processFinalAuditNotification(ApplicationMessage message) {
        logger.info("处理终审通过通知 - 学生[{}]的申请[{}]", message.getStudentName(), message.getApplicationName());

        try {
            com.yb.entity.ApplicationInfoEntity app = shenqingxinxiService.getById(message.getApplicationId());
            if (app != null && app.getStudentEmail() != null && !app.getStudentEmail().isEmpty()) {
                String subject = "【奖助学金管理系统】奖学金评审结果通知";
                String content = buildFinalAuditEmail(
                        message.getStudentName(),
                        message.getStudentNumber(),
                        message.getApplicationName(),
                        message.getAmount(),
                        app.getAuditStatus(),
                        app.getAuditReply());
                emailUtil.sendHtmlEmail(app.getStudentEmail(), subject, content);
            } else {
                logger.warn("未找到学生邮箱，跳过邮件通知: applicationId={}", message.getApplicationId());
            }
        } catch (Exception e) {
            logger.error("发送终审邮件通知失败: applicationId={}", message.getApplicationId(), e);
        }
    }

    private String buildFinalAuditEmail(String studentName, String studentNumber,
                                          String appName, Double amount, String status, String reply) {
        return "<html><body>" +
                "<h3>奖助学金管理系统 - 奖学金评审结果通知</h3>" +
                "<p>" + (studentName != null ? studentName : "同学") + "，您好！</p>" +
                "<p>您申请的奖助学金项目已有最终评审结果，详情如下：</p>" +
                "<table border='1' cellpadding='5' cellspacing='0'>" +
                "<tr><td><b>学生姓名</b></td><td>" + (studentName != null ? studentName : "") + "</td></tr>" +
                "<tr><td><b>学号</b></td><td>" + (studentNumber != null ? studentNumber : "") + "</td></tr>" +
                "<tr><td><b>申请项目</b></td><td>" + (appName != null ? appName : "") + "</td></tr>" +
                "<tr><td><b>申请金额</b></td><td>" + (amount != null ? amount + " 元" : "") + "</td></tr>" +
                "<tr><td><b>评审结果</b></td><td>" + (AuditStatus.终审.getLabel().equals(status) ? "已通过" : (status != null ? status : "")) + "</td></tr>" +
                "<tr><td><b>审核意见</b></td><td>" + (reply != null ? reply : "") + "</td></tr>" +
                "</table>" +
                "<p>请登录系统查看详情。</p>" +
                "<p><small>此邮件由系统自动发送，请勿回复。</small></p>" +
                "</body></html>";
    }

    private String buildCounselorReviewEmail(String studentName, String studentNumber,
                                              String appName, Double amount) {
        return "<html><body>" +
                "<h3>奖助学金管理系统 - 辅导员审核通过通知</h3>" +
                "<p>您好，辅导员已审核通过以下申请，请教务处进行最终审批：</p>" +
                "<table border='1' cellpadding='5' cellspacing='0'>" +
                "<tr><td><b>学生姓名</b></td><td>" + (studentName != null ? studentName : "") + "</td></tr>" +
                "<tr><td><b>学号</b></td><td>" + (studentNumber != null ? studentNumber : "") + "</td></tr>" +
                "<tr><td><b>申请项目</b></td><td>" + (appName != null ? appName : "") + "</td></tr>" +
                "<tr><td><b>申请金额</b></td><td>" + (amount != null ? amount + " 元" : "") + "</td></tr>" +
                "</table>" +
                "<p>请及时登录系统进行最终审批。</p>" +
                "<p><small>此邮件由系统自动发送，请勿回复。</small></p>" +
                "</body></html>";
    }
}

package com.yb.utils;

import jakarta.mail.internet.MimeMessage;
import java.io.File;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class EmailUtil {

    private static final Logger logger = LoggerFactory.getLogger(EmailUtil.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    private volatile String lastError;

    public String getLastError() {
        return lastError;
    }

    public boolean sendEmail(String to, String subject, String content) {
        lastError = null;
        if (StringUtils.isBlank(from)) {
            lastError = "未配置发件邮箱 spring.mail.username（或环境变量 SPRING_MAIL_USERNAME）";
            logger.warn(lastError);
            return false;
        }
        if (StringUtils.isBlank(to)) {
            lastError = "收件邮箱为空";
            logger.warn(lastError);
            return false;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to.trim());
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            logger.info("邮件已发送至: {}, 主题: {}", to, subject);
            return true;
        } catch (Exception e) {
            lastError = e.getMessage();
            logger.error("邮件发送失败: to={}, subject={}", to, subject, e);
            return false;
        }
    }

    public boolean sendHtmlEmail(String to, String subject, String htmlContent) {
        return sendEmail(to, subject, htmlContent);
    }

    /**
     * 发送带附件的邮件
     *
     * @param attachmentBytes 附件内容
     * @param attachmentFileName 附件文件名（展示用）
     */
    public boolean sendEmailWithAttachment(String to, String subject, String htmlContent,
            byte[] attachmentBytes, String attachmentFileName) {
        lastError = null;
        if (StringUtils.isBlank(from)) {
            lastError = "未配置发件邮箱 spring.mail.username（或环境变量 SPRING_MAIL_USERNAME）";
            logger.warn(lastError);
            return false;
        }
        if (StringUtils.isBlank(to)) {
            lastError = "收件邮箱为空";
            return false;
        }
        if (attachmentBytes == null || attachmentBytes.length == 0) {
            lastError = "附件内容为空";
            return false;
        }
        if (StringUtils.isBlank(attachmentFileName)) {
            attachmentFileName = "attachment.bin";
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to.trim());
            helper.setSubject(subject);
            helper.setText(htmlContent != null ? htmlContent : "", true);
            helper.addAttachment(attachmentFileName, () -> new java.io.ByteArrayInputStream(attachmentBytes));
            mailSender.send(message);
            logger.info("带附件邮件已发送至: {}, 附件: {}", to, attachmentFileName);
            return true;
        } catch (Exception e) {
            lastError = e.getMessage();
            logger.error("带附件邮件发送失败: to={}, subject={}", to, subject, e);
            return false;
        }
    }

    /**
     * 从本地文件发送附件（备用）
     */
    public boolean sendEmailWithAttachmentFile(String to, String subject, String htmlContent,
            File attachmentFile) {
        lastError = null;
        if (attachmentFile == null || !attachmentFile.isFile()) {
            lastError = "附件文件不存在";
            return false;
        }
        try {
            byte[] data = java.nio.file.Files.readAllBytes(attachmentFile.toPath());
            return sendEmailWithAttachment(to, subject, htmlContent, data, attachmentFile.getName());
        } catch (Exception e) {
            lastError = e.getMessage();
            return false;
        }
    }
}

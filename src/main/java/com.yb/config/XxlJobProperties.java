package com.yb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "xxl.job")
public class XxlJobProperties {

    private boolean enabled = true;
    private String accessToken = "";
    private Admin admin = new Admin();
    private Executor executor = new Executor();

    @Data
    public static class Admin {
        private String addresses = "http://127.0.0.1:8088/xxl-job-admin";
    }

    @Data
    public static class Executor {
        private String appname = "scholarship-executor";
        private String address = "";
        private String ip = "";
        private int port = 9999;
        private String logpath = "./logs/xxl-job";
        private int logretentiondays = 30;
    }
}

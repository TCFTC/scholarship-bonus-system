package com.yb.config;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "bailian")
public class AIConfig {

    private static final Logger log = LoggerFactory.getLogger(AIConfig.class);

    /** 与 application.yml 中 bailian.api-key 默认值保持一致 */
    private static final String DEFAULT_API_KEY = "sk-181f54afc7304888bf752dad25550940";

    private String apiKey;
    private String model = "qwen-plus";
    private String url;
    private String embeddingUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings";
    private String embeddingModel = "text-embedding-v2";

    /**
     * 环境变量 BAILIAN_API_KEY= 空字符串时会覆盖 Spring 占位符默认值，此处做兜底。
     */
    public String getApiKey() {
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKey;
        }
        log.warn("[AI] BAILIAN_API_KEY 未配置或为空，使用 application.yml 内置默认密钥");
        return DEFAULT_API_KEY;
    }
}

package com.yb.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(XxlJobProperties.class)
@ConditionalOnProperty(prefix = "xxl.job", name = "enabled", havingValue = "true", matchIfMissing = true)
public class XxlJobConfig {

    private static final Logger log = LoggerFactory.getLogger(XxlJobConfig.class);

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor(XxlJobProperties props) {
        XxlJobProperties.Executor exec = props.getExecutor();
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(props.getAdmin().getAddresses());
        executor.setAppname(exec.getAppname());
        executor.setAddress(exec.getAddress());
        executor.setIp(exec.getIp());
        executor.setPort(exec.getPort());
        executor.setAccessToken(props.getAccessToken());
        executor.setLogPath(exec.getLogpath());
        executor.setLogRetentionDays(exec.getLogretentiondays());
        log.info("XXL-JOB executor started: appname={}, admin={}, port={}",
                exec.getAppname(), props.getAdmin().getAddresses(), exec.getPort());
        return executor;
    }
}

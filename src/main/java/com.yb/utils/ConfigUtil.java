package com.yb.utils;

import com.alibaba.fastjson.JSONObject;
import com.yb.entity.ConfigEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 配置工具类，用于外部访问Redis缓存的配置
 */
@Component
public class ConfigUtil {

    private static RedisTemplate<String, Object> redisTemplate;

    private static final String CONFIG_CACHE_KEY_PREFIX = "config:";

    @Autowired
    public void setRedisTemplate(RedisTemplate<String, Object> redisTemplate) {
        ConfigUtil.redisTemplate = redisTemplate;
    }

    /**
     * 根据配置名获取配置实体
     *
     * @param name 配置名
     * @return 配置实体
     */
    public static ConfigEntity getConfig(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        String cacheKey = CONFIG_CACHE_KEY_PREFIX + name;
        return (ConfigEntity) redisTemplate.opsForValue().get(cacheKey);
    }

    /**
     * 根据配置名获取配置值
     *
     * @param name 配置名
     * @return 配置值
     */
    public static String getConfigValue(String name) {
        ConfigEntity config = getConfig(name);
        return config != null ? config.getValue() : null;
    }

    /**
     * 根据配置名和JSON key获取配置值
     *
     * @param name 配置名
     * @param jsonKey 配置JSON对象中的key
     * @return 配置值
     */
    public static String getConfigValue(String name, String jsonKey) {
        ConfigEntity config = getConfig(name);
        if (config != null && config.getValue() != null) {
            try {
                return JSONObject.parseObject(config.getValue()).getString(jsonKey);
            } catch (Exception e) {
                return config.getValue();
            }
        }
        return null;
    }

    /**
     * 根据配置名获取配置URL
     *
     * @param name 配置名
     * @return 配置URL
     */
    public static String getConfigUrl(String name) {
        ConfigEntity config = getConfig(name);
        if (config != null) {
            Object url = CommonUtil.getPropertyByFieldNames(config, "url");
            return url != null ? url.toString() : null;
        }
        return null;
    }

    /**
     * 根据配置名获取配置类型
     *
     * @param name 配置名
     * @return 配置类型
     */
    public static String getConfigType(String name) {
        ConfigEntity config = getConfig(name);
        return config != null ? config.getType() : null;
    }
}

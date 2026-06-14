package com.yb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.dao.ConfigDao;
import com.yb.entity.ConfigEntity;
import com.yb.service.ConfigService;
import com.yb.utils.PageUtils;
import com.yb.utils.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


/**
 * 系统用户
 */
@Service("configService")
public class ConfigServiceImpl extends ServiceImpl<ConfigDao, ConfigEntity> implements ConfigService {

	@Autowired
	private RedisTemplate<String, Object> redisTemplate;

	private static final String CONFIG_CACHE_KEY_PREFIX = "config:";
	private static final long CONFIG_CACHE_EXPIRE = 3600;

	@PostConstruct
	public void initConfigCache() {
		List<ConfigEntity> configList = baseMapper.selectList(new QueryWrapper<ConfigEntity>());
		for (ConfigEntity config : configList) {
			String cacheKey = CONFIG_CACHE_KEY_PREFIX + config.getName();
			redisTemplate.opsForValue().set(cacheKey, config, CONFIG_CACHE_EXPIRE, TimeUnit.SECONDS);
		}
	}

	/**
	 * 根据name获取配置（优先从Redis缓存获取）
	 *
	 * @param name 配置名称
	 * @return 配置实体
	 */
	public ConfigEntity getConfigByName(String name) {
		String cacheKey = CONFIG_CACHE_KEY_PREFIX + name;

		ConfigEntity config = (ConfigEntity) redisTemplate.opsForValue().get(cacheKey);
		if (config == null) {
			config = this.getOne(new QueryWrapper<ConfigEntity>().eq("name", name));
			if (config != null) {
				redisTemplate.opsForValue().set(cacheKey, config, CONFIG_CACHE_EXPIRE, TimeUnit.SECONDS);
			}
		}
		return config;
	}

	@Override
	public PageUtils queryPage(Map<String, Object> params, QueryWrapper<ConfigEntity> wrapper) {
		Page<ConfigEntity> page = baseMapper.selectPage(
				new Query<ConfigEntity>(params).getPage(),
				wrapper
		);
		return new PageUtils(page);
	}

	/**
	 * 重写更新方法，同步更新Redis缓存
	 */
	@Override
	@Transactional
	public boolean updateById(ConfigEntity entity) {
		boolean result = super.updateById(entity);
		if (result) {
			String cacheKey = CONFIG_CACHE_KEY_PREFIX + entity.getName();
			redisTemplate.opsForValue().set(cacheKey, entity, CONFIG_CACHE_EXPIRE, TimeUnit.SECONDS);
		}
		return result;
	}

	/**
	 * 重写插入方法，同步更新Redis缓存
	 */
	@Override
	@Transactional
	public boolean save(ConfigEntity entity) {
		boolean result = super.save(entity);
		if (result) {
			String cacheKey = CONFIG_CACHE_KEY_PREFIX + entity.getName();
			redisTemplate.opsForValue().set(cacheKey, entity, CONFIG_CACHE_EXPIRE, TimeUnit.SECONDS);
		}
		return result;
	}

	/**
	 * 重写保存或更新方法，同步更新Redis缓存
	 */
	@Override
	@Transactional
	public boolean saveOrUpdate(ConfigEntity entity) {
		boolean result = super.saveOrUpdate(entity);
		if (result) {
			String cacheKey = CONFIG_CACHE_KEY_PREFIX + entity.getName();
			redisTemplate.opsForValue().set(cacheKey, entity, CONFIG_CACHE_EXPIRE, TimeUnit.SECONDS);
		}
		return result;
	}

	/**
	 * 重写删除方法，同步更新Redis缓存
	 */
	@Override
	@Transactional
	public boolean removeBatchByIds(Collection<?> idList) {
		List<ConfigEntity> configs = this.listByIds((Collection<? extends Serializable>) idList);
		boolean result = super.removeBatchByIds(idList);
		if (result) {
			for (ConfigEntity config : configs) {
				String cacheKey = CONFIG_CACHE_KEY_PREFIX + config.getName();
				redisTemplate.delete(cacheKey);
			}
		}
		return result;
	}
}

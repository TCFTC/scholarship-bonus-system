package com.yb.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;

/**
 * 系统日志
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("syslog")
@Data
@NoArgsConstructor
public class SyslogEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 用户名
	 */

	private String username;

	/**
	 * 用户操作
	 */

	private String operation;

	/**
	 * 请求方法
	 */

	private String method;

	/**
	 * 请求参数
	 */

	private String params;

	/**
	 * 请求时长(毫秒)
	 */

	private Long time;

	/**
	 * IP地址
	 */

	private String ip;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

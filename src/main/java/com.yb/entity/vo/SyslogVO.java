package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 系统日志
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class SyslogVO  implements Serializable {
	private static final long serialVersionUID = 1L;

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
}

package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 短信验证码
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class SmsVerificationCodeVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 角色
	 */

	private String role;

	/**
	 * 验证码
	 */

	private String code;
}

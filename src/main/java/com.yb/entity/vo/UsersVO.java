package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 管理员
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class UsersVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 密码
	 */

	private String password;

	/**
	 * 角色
	 */

	private String role;

	/**
	 * 头像
	 */

	private String image;
}

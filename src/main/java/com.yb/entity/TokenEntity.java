package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * token表
 */
@TableName("token")
@Data
@NoArgsConstructor
public class TokenEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * 用户id
	 */
	private Long userId;

	/**
	 * 用户名
	 */
	private String username;

	/**
	 * 表名
	 */
	private String tableName;

	/**
	 * 角色
	 */
	private String role;

	/**
	 * token
	 */
	private String token;

	/**
	 * 过期时间
	 */
	private Date expiratedTime;

	/**
	 * 新增时间
	 */
	private Date addTime;

	public TokenEntity(Long userId, String username, String tableName,String role, String token, Date expiratedTime) {
		super();
		this.userId = userId;
		this.username = username;
		this.tableName = tableName;
		this.role = role;
		this.token = token;
		this.expiratedTime = expiratedTime;
}
}

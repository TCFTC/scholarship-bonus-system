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
 * 管理员
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("users")
@Data
@NoArgsConstructor
public class UsersEntity<T> implements Serializable {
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

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

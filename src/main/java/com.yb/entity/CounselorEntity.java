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
 * 辅导员
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@TableName("counselor")
@Data
@NoArgsConstructor
public class CounselorEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 辅导账号 (主键)
	 */
    @TableId
	private String counselorAccount;

	/**
	 * 密码
	 */

	private String password;

	/**
	 * 辅导姓名
	 */

	private String counselorName;

	/**
	 * 性别
	 */

	private String gender;

	/**
	 * 年龄
	 */

	private String age;

	/**
	 * 电话
	 */

	private String phone;

	/**
	 * 头像
	 */

	private String avatar;

	/**
	 * 院系
	 */

	private String department;

	/**
	 * 班级
	 */

	private String className;

	/**
	 * 办公地点
	 */

	private String officeLocation;
		/**
		 * 邮箱
		 */
		private String email;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

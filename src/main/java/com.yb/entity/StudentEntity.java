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
 * 学生
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@TableName("student")
@Data
@NoArgsConstructor
public class StudentEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId
	private Long id;
	/**
	 * 学号
	 */

	private String studentNo;

	/**
	 * 密码
	 */

	private String password;

	/**
	 * 学生姓名
	 */

	private String studentName;

	/**
	 * 性别
	 */

	private String gender;

	/**
	 * 院系
	 */

	private String department;

	/**
	 * 班级
	 */

	private String className;

	/**
	 * 头像
	 */

	private String avatar;

	/**
	 * 学分
	 */

	private Double credit;

	/**
	 * 手机号
	 */

	private String phone;

	/**
	 * 密保问题
	 */

	private String passwordQuestion;

	/**
	 * 密保答案
	 */

	private String passwordAnswer;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

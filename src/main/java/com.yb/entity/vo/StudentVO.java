package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 学生
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@Data
@NoArgsConstructor
public class StudentVO  implements Serializable {
	private static final long serialVersionUID = 1L;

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
}

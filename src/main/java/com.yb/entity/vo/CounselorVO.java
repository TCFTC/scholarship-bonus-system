package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 辅导员
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@Data
@NoArgsConstructor
public class CounselorVO  implements Serializable {
	private static final long serialVersionUID = 1L;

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
}

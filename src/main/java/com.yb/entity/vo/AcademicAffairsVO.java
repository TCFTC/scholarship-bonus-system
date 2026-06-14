package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 教务
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@Data
@NoArgsConstructor
public class AcademicAffairsVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 密码
	 */

	private String password;

	/**
	 * 教务姓名
	 */

	private String academicName;

	/**
	 * 性别
	 */

	private String gender;

	/**
	 * 年龄
	 */

	private Integer age;

	/**
	 * 电话
	 */

	private String phone;

	/**
	 * 办公地点
	 */

	private String officeLocation;

	/**
	 * 头像
	 */

	private String avatar;
}

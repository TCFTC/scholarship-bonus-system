package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 教务
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@TableName("academic_affairs")
@Data
@NoArgsConstructor
public class AcademicAffairsEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId
	private Long id;
	/**
	 * 教务账号
	 */

	private String academicAccount;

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
		/**
		 * 邮箱
		 */
		private String email;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

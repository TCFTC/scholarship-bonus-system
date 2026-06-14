package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 异议处理
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class ObjectionProcessVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 学号
	 */

	private String studentNo;

	/**
	 * 学生姓名
	 */

	private String studentName;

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
	 * 辅导账号
	 */

	private String counselorAccount;

	/**
	 * 辅导姓名
	 */

	private String counselorName;

	/**
	 * 申诉材料
	 */

	private String appealMaterial;

	/**
	 * 申诉时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date appealTime;

	/**
	 * 是否审核
	 */

	private String auditStatus;

	/**
	 * 审核回复
	 */

	private String auditReply;
}

package com.yb.entity.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 申请信息
 * 接收传参的实体类
 *（实际开发中配合移动端接口开发手动去掉些没用的字段， 后端一般用entity就够用了）
 * 取自ModelAndView 的model名称
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@Data
@NoArgsConstructor
public class ApplicationInfoModel  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 金额
	 */

	private Double totalAmount;

	/**
	 * 文件类型
	 */

	private String fileType;

	/**
	 * 学号
	 */

	private String studentNo;

	/**
	 * 学生姓名
	 */

	private String studentName;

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
	 * 上传文件
	 */

	private String uploadedFile;

	/**
	 * 申请时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date applicationTime;

	/**
	 * 是否审核
	 */

	private String auditStatus;

	/**
	 * 审核回复
	 */

	private String auditReply;
}

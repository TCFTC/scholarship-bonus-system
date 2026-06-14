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
 * 申请信息
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@TableName("application_info")
@Data
@NoArgsConstructor
public class ApplicationInfoEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 申请名称
	 */

	private String businessName;

	/**
	 * 申请类别（奖学金项目/助学金项目/优秀干部/其他）
	 */
	private String applicationCategory;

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
	 * 审核状态: 1=未审批 2=初审 3=终审 4=结束
	 * @see com.yb.enums.AuditStatus
	 */

	private String auditStatus;

	/**
	 * 审核回复
	 */

	private String auditReply;

	/**
	 * 学生邮箱
	 */
	private String studentEmail;

	/**
	 * 辅导员邮箱
	 */
	private String counselorEmail;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;

	public String getYewumingcheng() { return businessName; }
	public void setYewumingcheng(String yewumingcheng) { this.businessName = yewumingcheng; }
	public Double getAlljine() { return totalAmount; }
	public void setAlljine(Double alljine) { this.totalAmount = alljine; }
	public String getWenjianleixing() { return fileType; }
	public void setWenjianleixing(String wenjianleixing) { this.fileType = wenjianleixing; }
	public String getShangchuanwenjian() { return uploadedFile; }
	public void setShangchuanwenjian(String shangchuanwenjian) { this.uploadedFile = shangchuanwenjian; }
	public Date getShenqingshijian() { return applicationTime; }
	public void setShenqingshijian(Date shenqingshijian) { this.applicationTime = shenqingshijian; }
}

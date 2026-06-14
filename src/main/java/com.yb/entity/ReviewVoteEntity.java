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
 * 评议投票
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@TableName("review_vote")
@Data
@NoArgsConstructor
public class ReviewVoteEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 标题
	 */

	private String title;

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
	 * 票数
	 */

	private Integer voteCount;

	/**
	 * 发布时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date publishTime;

	/**
	 * 终止期限
	 */
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date terminationDeadline;

	/**
	 * 投票状态：进行中 / 已截止
	 */
	private String voteStatus;

	/**
	 * 辅导账号
	 */

	private String counselorAccount;

	/**
	 * 辅导姓名
	 */

	private String counselorName;

	/**
	 * 评论数
	 */

	private Integer discussCount;

	/**
	 * 是否提交教务审核（是/否）
	 */
	private String submitToAcademic;

	/**
	 * 教务审核状态（无需审核/待教务审核/已通过/未通过）
	 */
	private String academicAuditStatus;

	/**
	 * 教务审核意见
	 */
	private String academicAuditReply;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

package com.yb.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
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
 * 班级公告
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("class_announcement")
@Data
@NoArgsConstructor
public class ClassAnnouncementEntity<T> implements Serializable {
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
	 * 内容
	 */

	private String content;

	/**
	 * 发布时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date publishTime;

	/**
	 * 图片
	 */

	private String picture;

	/**
	 * 辅导账号
	 */

	private String counselorAccount;

	/**
	 * 辅导姓名
	 */

	private String counselorName;

	/**
	 * 院系
	 */

	private String department;

	/**
	 * 班级
	 */

	private String className;

	/**
	 * 倒计结束时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date reverseTime;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

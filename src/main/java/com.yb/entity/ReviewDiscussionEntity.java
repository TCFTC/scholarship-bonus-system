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
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;

/**
 * 评论
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("review_discussion")
@Data
@NoArgsConstructor
public class ReviewDiscussionEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 关联表id
	 */

	@JsonProperty("refid")
	@JsonAlias({"refId", "ref_id"})
	@TableField("ref_id")
	private Long refId;

	/**
	 * 关联业务表：review_vote / business_info
	 */
	@JsonProperty("refTable")
	@JsonAlias({"ref_table"})
	@TableField("ref_table")
	private String refTable;

	/**
	 * 用户id
	 */

	@JsonProperty("userid")
	@JsonAlias({"userId", "user_id"})
	@TableField("user_id")
	private Long userId;

	/**
	 * 头像
	 */

	@JsonProperty("avatarurl")
	@JsonAlias({"avatarUrl", "avatar_url"})
	@TableField("avatar_url")
	private String avatarUrl;

	/**
	 * 用户名
	 */

	private String nickname;

	/**
	 * 评论内容
	 */

	private String content;

	/**
	 * 回复内容
	 */

	private String reply;

	/**
	 * 赞
	 */

	private Integer thumbsUpCount;

	/**
	 * 踩
	 */

	private Integer crazyCount;

	/**
	 * 置顶(1:置顶,0:非置顶)
	 */

	private Integer isTop;

	/**
	 * 赞用户ids
	 */

	@JsonProperty("tuserids")
	@TableField("tuser_ids")
	private String tUserIds;

	/**
	 * 踩用户ids
	 */

	@JsonProperty("cuserids")
	@TableField("cuser_ids")
	private String cUserIds;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	@JsonProperty("addtime")
	@JsonAlias({"addTime", "add_time"})
	@TableField("add_time")
	private Date addTime;
}

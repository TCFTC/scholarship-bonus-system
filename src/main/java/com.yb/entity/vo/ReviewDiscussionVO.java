package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 评论
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class ReviewDiscussionVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 用户id
	 */

	private Long userId;

	/**
	 * 头像
	 */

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

	private String tUserIds;

	/**
	 * 踩用户ids
	 */

	private String cUserIds;
}

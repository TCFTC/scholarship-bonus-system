package com.yb.entity.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 评论
 * 接收传参的实体类
 *（实际开发中配合移动端接口开发手动去掉些没用的字段， 后端一般用entity就够用了）
 * 取自ModelAndView 的model名称
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class ReviewDiscussionModel  implements Serializable {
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

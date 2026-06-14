package com.yb.entity.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 收藏表
 * 接收传参的实体类
 *（实际开发中配合移动端接口开发手动去掉些没用的字段， 后端一般用entity就够用了）
 * 取自ModelAndView 的model名称
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class StoreupModel  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 商品id
	 */

	private Long refId;

	/**
	 * 表名
	 */

	private String tableName;

	/**
	 * 名称
	 */

	private String name;

	/**
	 * 图片
	 */

	private String picture;

	/**
	 * 类型
	 */

	private String type;

	/**
	 * 推荐类型
	 */

	private String intelType;

	/**
	 * 备注
	 */

	private String remark;
}

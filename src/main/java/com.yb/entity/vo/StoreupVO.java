package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 收藏表
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class StoreupVO  implements Serializable {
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

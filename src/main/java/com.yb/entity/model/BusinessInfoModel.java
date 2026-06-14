package com.yb.entity.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 业务信息
 * 接收传参的实体类
 *（实际开发中配合移动端接口开发手动去掉些没用的字段， 后端一般用entity就够用了）
 * 取自ModelAndView 的model名称
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@Data
@NoArgsConstructor
public class BusinessInfoModel  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 金额
	 */

	private Double amount;

	/**
	 * 所需文件
	 */

	private String requiredFile;

	/**
	 * 图片
	 */

	private String picture;

	/**
	 * 最近点击时间
	 */

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date clickTime;

	/**
	 * 收藏数
	 */

	private Integer storeupCount;
}

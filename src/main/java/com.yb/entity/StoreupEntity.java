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
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;

/**
 * 收藏表
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("storeup")
@Data
@NoArgsConstructor
public class StoreupEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@JsonAlias({"userid", "user_id"})
	private Long userId;

	/**
	 * 商品id
	 */
	@JsonAlias({"refid", "ref_id"})
	private Long refId;

	/**
	 * 表名
	 */
	@JsonAlias({"tablename", "table_name"})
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
	@JsonAlias({"inteltype", "intel_type"})
	private String intelType;

	/**
	 * 备注
	 */

	private String remark;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;
}

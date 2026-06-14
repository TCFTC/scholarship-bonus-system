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
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;

/**
 * 业务信息
 * 数据库通用操作实体类（普通增删改查）
 * @author
 * @email
 * @date 2025-11-26 21:40:32
 */
@TableName("business_info")
@Data
@NoArgsConstructor
public class BusinessInfoEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
    @TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 业务名称
	 */

	private String businessName;

	/**
	 * 项目类别（奖学金项目/助学金项目/优秀干部/其他）
	 */
	private String projectCategory;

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

	/**
	 * 评论数
	 */
	private Integer discussCount;

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addTime;

	@JsonIgnore
	public String getYewumingcheng() { return businessName; }
	@JsonIgnore
	public void setYewumingcheng(String yewumingcheng) { this.businessName = yewumingcheng; }
	@JsonIgnore
	public Double getJine() { return amount; }
	@JsonIgnore
	public void setJine(Double jine) { this.amount = jine; }
	@JsonIgnore
	public String getSuoxuwenjian() { return requiredFile; }
	@JsonIgnore
	public void setSuoxuwenjian(String suoxuwenjian) { this.requiredFile = suoxuwenjian; }
	@JsonIgnore
	public String getTupian() { return picture; }
	@JsonIgnore
	public void setTupian(String tupian) { this.picture = tupian; }
	@JsonIgnore
	public Integer getStoreupnum() { return storeupCount; }
	@JsonIgnore
	public void setStoreupnum(Integer storeupnum) { this.storeupCount = storeupnum; }
}

package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
* 类说明 :
*/
@TableName("config")
@Data
@NoArgsConstructor
public class ConfigEntity implements Serializable{
private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
	private Long id;

	/**
	 * key
	 */
	private String name;

	/**
	 * value
	 */
	private String value;

	/**
	 * type
	 */
	private String type;

    /**
     * url
     */
    private String url;
}
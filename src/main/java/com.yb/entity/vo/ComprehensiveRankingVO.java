package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;

/**
 * 综合排名
 * @author
 * @email
 * @date 2025-11-26 21:40:31
 */
@Data
@NoArgsConstructor
public class ComprehensiveRankingVO  implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 学生姓名
	 */

	private String studentName;

	/**
	 * 院系
	 */

	private String department;

	/**
	 * 班级
	 */

	private String className;

	/**
	 * 学分
	 */

	private Double credit;

	/**
	 * 成绩
	 */

	private Double score;

	/**
	 * 排名
	 */

	private Integer ranking;

	/**
	 * 头像
	 */

	private String avatar;

	/**
	 * 辅导账号
	 */

	private String counselorAccount;

	/**
	 * 辅导姓名
	 */

	private String counselorName;
}

/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.common.model;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.utils.Func;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页模型
 *
 * @author Chill
 */
@Data
public class PgPage<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 查询数据列表
	 */
	private List<T> list = new ArrayList<>();

	/**
	 * 总数
	 */
	private int totalCount = 0;
	/**
	 * 每页显示条数，默认 10
	 */
	private int pageSize = 10;

	/**
	 * 当前页
	 */
	private int pageNo = 1;

	private String orderBy;

	private String orderType;

	/**
	 * mybatis-plus分页模型转化
	 *
	 * @param page 分页实体类
	 * @return BladePage<T>
	 */
	public static <T> PgPage<T> of(IPage<T> page) {
		PgPage<T> bladePage = new PgPage<>();
		bladePage.setList(page.getRecords());
		bladePage.setTotalCount(Integer.parseInt(String.valueOf(page.getTotal())));
		bladePage.setPageSize(Integer.parseInt(String.valueOf(page.getSize())));
		bladePage.setPageNo(Integer.parseInt(String.valueOf(page.getCurrent())));
		return bladePage;
	}

	/**
	 * mybatis-plus分页模型转化
	 *
	 * @param page 分页实体类
	 * @return BladePage<T>
	 */
	public static <T> PgPage<T> of(BladePage<T> page) {
		PgPage<T> bladePage = new PgPage<>();
		bladePage.setList(page.getRecords());
		bladePage.setTotalCount(Func.toInt(page.getTotal()));
		bladePage.setPageSize(Func.toInt(page.getSize()));
		bladePage.setPageNo(Func.toInt(page.getCurrent()));
		return bladePage;
	}

	public long getTotalPage() {
		return (this.totalCount % this.pageSize == 0L) ? (this.totalCount / this.pageSize) : (
				this.totalCount / this.pageSize + 1L);
	}
}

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
package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.operation.entity.StoreProductCategory;
import org.springblade.operation.model.vo.ProductCategoryListVO;

import java.util.List;

/**
 * 商城商品類目管理 服务类
 *
 * @author BladeX
 * @since 2022-11-10
 */
public interface IStoreProductCategoryService extends IService<StoreProductCategory> {

	PgPage<ProductCategoryListVO> getStoreProductCategoryList(PageDTO pageDTO);

	List<ProductCategoryListVO> getHotStoreProductCategoryList(Integer limit);
}

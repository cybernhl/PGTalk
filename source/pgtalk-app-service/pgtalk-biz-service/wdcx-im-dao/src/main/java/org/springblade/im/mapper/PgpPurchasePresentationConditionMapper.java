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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;
import org.springblade.im.activity.vo.PgpPurchasePresentationConditionVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pgp活动 Mapper 接口
 *
 * @author BladeX
 * @since 2021-09-02
 */
public interface PgpPurchasePresentationConditionMapper extends BaseMapper<PgpPurchasePresentationCondition> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param
	 * @return
	 */
	List<PgpPurchasePresentationConditionVO> selectPgpPurchasePresentationConditionPage(IPage page, PgpPurchasePresentationConditionVO pgpPurchasePresentationConditionVO);

	List<PgpPurchasePresentationCondition> selectPresentationCondition(@Param("activityId") Long activityId, @Param("money") BigDecimal money);

	/**
	 * 滿贈活動最大獎勵
	 * @param activityId
	 * @param money
	 * @return
	 */
	List<PgpPurchasePresentationCondition> selectMaxPresentationCondition(@Param("activityId") Long activityId, @Param("money") BigDecimal money);
}

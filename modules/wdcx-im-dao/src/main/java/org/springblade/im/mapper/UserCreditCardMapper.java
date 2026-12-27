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

import org.apache.ibatis.annotations.Select;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.vo.CreditCardVO;
import org.springblade.im.user.vo.UserCreditCardVO;
import org.springblade.im.excel.UserCreditCardExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 信用卡 Mapper 接口
 *
 * @author BladeX
 * @since 2021-09-11
 */
public interface UserCreditCardMapper extends BaseMapper<UserCreditCard> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userCreditCard
	 * @return
	 */
	List<UserCreditCardVO> selectUserCreditCardPage(IPage page, UserCreditCardVO userCreditCard);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<UserCreditCardExcelVo> exportUserCreditCard(@Param(Constants.WRAPPER) Wrapper<UserCreditCard> wrapper);

	@Select("select id, CONCAT('**** **** **** ',RIGHT(card_no,4)) as card_no, card_name, sort from im_user_credit_card where user_id = #{userId} order by sort desc")
	List<CreditCardVO> getCreditCardList(@Param("userId") Long userId);

}

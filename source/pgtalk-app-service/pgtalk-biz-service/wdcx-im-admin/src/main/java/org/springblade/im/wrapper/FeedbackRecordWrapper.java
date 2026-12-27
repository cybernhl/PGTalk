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
package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.im.operation.vo.FeedbackRecordVO;
import org.springblade.system.cache.DictCache;

import java.util.Objects;

/**
 * 问题反馈记录包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2020-04-12
 */
public class FeedbackRecordWrapper extends BaseEntityWrapper<FeedbackRecord, FeedbackRecordVO>  {

	public static FeedbackRecordWrapper build() {
		return new FeedbackRecordWrapper();
 	}

	@Override
	public FeedbackRecordVO entityVO(FeedbackRecord feedbackRecord) {
		FeedbackRecordVO feedbackRecordVO = Objects.requireNonNull(BeanUtil.copy(feedbackRecord, FeedbackRecordVO.class));

		feedbackRecordVO.setTypeStr(DictCache.getValue("feedback_type", feedbackRecord.getType()));

		return feedbackRecordVO;
	}

}

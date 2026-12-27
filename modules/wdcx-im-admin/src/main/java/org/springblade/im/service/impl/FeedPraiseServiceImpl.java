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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.feed.entity.FeedPraise;
import org.springblade.im.feed.vo.FeedPraiseVO;
import org.springblade.im.mapper.FeedPraiseMapper;
import org.springblade.im.service.IFeedPraiseService;
import org.springblade.mongo.model.document.FeedPraiseDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 朋友圈点赞 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
@AllArgsConstructor
public class FeedPraiseServiceImpl extends ServiceImpl<FeedPraiseMapper, FeedPraise> implements IFeedPraiseService {

	private MongoTemplate mongoTemplate;

	@Override
	public IPage<FeedPraiseVO> selectFeedPraisePage(IPage<FeedPraiseVO> page, FeedPraiseVO feedPraise) {
		return page.setRecords(baseMapper.selectFeedPraisePage(page, feedPraise));
	}

	@Override
	public boolean removeFeedPraise(String feedIds) {
		List<FeedPraise> list = this.list(Wrappers.<FeedPraise>lambdaQuery().in(FeedPraise::getFeedId, Func.toLongList(feedIds)));
		if (list.size() > 0) {
			return true;
		}
		List<Long> ids = list.stream().map(item -> item.getId()).collect(Collectors.toList());
		boolean remove = this.removeByIds(ids);
		if (remove) {
			mongoTemplate.remove(Query.query(Criteria.where("_id").in(ids)), FeedPraiseDoc.class);
		}
		return remove;
	}

}

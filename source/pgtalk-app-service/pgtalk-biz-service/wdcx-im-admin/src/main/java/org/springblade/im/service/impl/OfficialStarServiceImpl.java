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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.OfficialStarExcelVo;
import org.springblade.im.feed.entity.OfficialStar;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.OfficialStarVO;
import org.springblade.im.mapper.OfficialStarMapper;
import org.springblade.im.service.IFeedService;
import org.springblade.im.service.IGroupMemberService;
import org.springblade.im.service.IOfficialStarService;
import org.springblade.im.service.IRecommendUserService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 官方標識 服务实现类
 *
 * @author BladeX
 * @since 2022-12-01
 */
@Service
@AllArgsConstructor
public class OfficialStarServiceImpl extends ServiceImpl<OfficialStarMapper, OfficialStar> implements IOfficialStarService {

	private final IRecommendUserService recommendUserService;

	private final IFeedService feedService;

	private final IGroupMemberService groupMemberService;

	private final DtpExecutor asyncTaskExecutor;

	@Override
	public IPage<OfficialStarVO> selectOfficialStarPage(IPage<OfficialStarVO> page, OfficialStarVO officialStar) {
		return page.setRecords(baseMapper.selectOfficialStarPage(page, officialStar));
	}

    @Override
    public List<OfficialStarExcelVo> exportOfficialStar(OfficialStar officialStar) {
        return baseMapper.exportOfficialStar(Condition.getQueryWrapper(officialStar));
    }

	@Override
	public boolean removeOfficialStar(Long id) {
		List<Long> userIds = recommendUserService.lambdaQuery().eq(RecommendUser::getIsOfficialStar, id).list().stream().map(RecommendUser::getUserId).collect(Collectors.toList());

		// 更新名人堂信息
		recommendUserService.lambdaUpdate().eq(RecommendUser::getIsOfficialStar, id).in(RecommendUser::getUserId, userIds).set(RecommendUser::getIsOfficialStar, 0).update();

		// 清理用戶緩存
		userIds.forEach(PGTalkUserCache::cleanCacheUser);

		asyncTaskExecutor.execute(() -> {
			// 變更朋友圈標識
			feedService.updateFeedOfficial(userIds, 0);
			// 變更群組標識
			userIds.forEach(userId -> groupMemberService.refreshGroupMemberCache(userId, 0));
		});

		// 刪除
		return this.removeById(id);
	}
}

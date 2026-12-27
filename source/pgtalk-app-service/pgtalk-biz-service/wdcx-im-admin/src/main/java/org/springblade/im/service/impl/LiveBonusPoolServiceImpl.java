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
import org.springblade.common.cache.live.LiveBonusPoolCacheManager;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.excel.LiveBonusPoolExcelVo;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.entity.LiveBonusPool;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.im.live.vo.LiveBonusPoolVO;
import org.springblade.im.mapper.LiveBonusPoolMapper;
import org.springblade.im.service.ILiveBonusPoolService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.util.AgoraUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 直播獎金池 服务实现类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Service
public class LiveBonusPoolServiceImpl extends ServiceImpl<LiveBonusPoolMapper, LiveBonusPool> implements ILiveBonusPoolService {

	@Autowired
	private LiveBonusPoolCacheManager liveBonusPoolCacheManager;
	@Autowired
	private ILiveRoomService liveRoomService;
	@Autowired
	private AgoraUtil agoraUtil;

	@Override
	public IPage<LiveBonusPoolVO> selectLiveBonusPoolPage(IPage<LiveBonusPoolVO> page, LiveBonusPoolVO liveBonusPool) {
		return page.setRecords(baseMapper.selectLiveBonusPoolPage(page, liveBonusPool));
	}

    @Override
    public List<LiveBonusPoolExcelVo> exportLiveBonusPool(LiveBonusPool liveBonusPool) {
        return baseMapper.exportLiveBonusPool(Condition.getQueryWrapper(liveBonusPool));
    }

	@Override
	public boolean resetLiveBonusPoolMoney(Long id) {
		LiveBonusPool liveBonusPool = this.getById(id);
		if (Func.isEmpty(liveBonusPool)) {
			return false;
		}
		liveBonusPool.setBonusPoolMoney(BigDecimal.ZERO);
		boolean update = this.updateById(liveBonusPool);
		if (update) {
			liveBonusPoolCacheManager.resetLiveBonusPoolMoney();
			sendBonusPoolMoneyChangeNotice(IMConstants.ROBOT_ID, liveBonusPool.getInitialMoney());
		}
		return update;
	}

	/**
	 * 發送獎金池金額變更消息
	 * @param userId
	 * @param bonusPoolMoney
	 */
	public void sendBonusPoolMoneyChangeNotice(Long userId, BigDecimal bonusPoolMoney) {
		// 開播的主播
		List<Long> openLiveAnchorIds = liveRoomService.getOpenLiveAnchorIds();
		ImUser user = PGTalkUserCache.getImUser(userId);
		String payload = Func.toJson(new AgoraMessagePayload()
			.setUserId(userId)
			.setUserName(user.getNickName())
			.setHeadUrl(user.getHeadUrl())
			.setType(LiveMessageType.BonusPoolMoneyChange.getMessageType())
			.setMessage(MoneyFormatUtils.toString(bonusPoolMoney)));
		openLiveAnchorIds.forEach(item -> {
			AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
			agoraMessageDTO.setChannel_name(AgoraConstant.LIVE + item);
			agoraMessageDTO.setEnable_historical_messaging(true);
			agoraMessageDTO.setPayload(payload);
			agoraUtil.sendMessage(userId, agoraMessageDTO);
		});
	}
}

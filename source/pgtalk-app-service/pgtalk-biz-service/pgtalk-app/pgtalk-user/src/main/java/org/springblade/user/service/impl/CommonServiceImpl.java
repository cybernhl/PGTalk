package org.springblade.user.service.impl;

import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.push.dto.PushBindDTO;
import org.springblade.im.push.feign.IPushClient;
import org.springblade.user.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 通用
 *
 * @author Tyd
 * @date 2020/12/03 20:11
 */
@Service
public class CommonServiceImpl implements CommonService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private IPushClient pushClient;

    @Override
	public boolean bindFcmDevice(Long userId, String token, String airShipToken, int device, Integer pushType) {
		PushBindDTO pushBindDTO = new PushBindDTO();
		pushBindDTO.setUserId(userId);
		pushBindDTO.setPushToken(token);
		pushBindDTO.setPushType(pushType);
		pushBindDTO.setOtherToken(airShipToken);
		pushBindDTO.setDevice(device);
		pushClient.bind(pushBindDTO);
		return true;
	}

    @Override
    public Result bindVoipDevice(Long userId, String token) {
		bladeStringRedis.hSet(IMConstants.VOIP_TOKENS_IOS_DEVICE, String.valueOf(userId), token);
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

}

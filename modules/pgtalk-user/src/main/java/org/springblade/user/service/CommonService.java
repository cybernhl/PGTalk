package org.springblade.user.service;

import org.springblade.common.utils.Result;

public interface CommonService {

    /**
     * 綁定token
     * @param userId
     * @param token
     * @param airShipToken
     * @param device
     * @return
     */
    boolean bindFcmDevice(Long userId, String token, String airShipToken, int device, Integer pushType);

    Result bindVoipDevice(Long userId, String token);

}

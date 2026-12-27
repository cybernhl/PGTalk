package org.springblade.im.push.service;

import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 用戶開啓勿擾模式
 */
@Service
public class UserIsTurnOnDoNotDisturbService {

    @Autowired
    private UserDoNotDisturbManager userDoNotDisturbManager;

    public boolean isTurnOnDoNotDisturb(Long userId) {
        Date now = DateUtils.now();
        String utd = userDoNotDisturbManager.getUserTurnOnDoNotDisturb(userId);
        if (utd == null) {
            return false;
        }
        return DateUtils.isInTime(utd, now);
    }

}

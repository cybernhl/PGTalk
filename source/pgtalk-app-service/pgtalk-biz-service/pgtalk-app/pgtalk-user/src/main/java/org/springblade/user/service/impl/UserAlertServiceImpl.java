package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.mapper.UserAlertMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAlert;
import org.springblade.user.service.UserAlertService;
import org.springblade.user.service.UserService;
import org.springblade.user.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class UserAlertServiceImpl extends ServiceImpl<UserAlertMapper, UserAlert> implements UserAlertService {

    @Autowired
    private MessageFactory msgFactory;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private UserService userService;

    @Override
    public int addUserAlert(long userId, String content, long seconds) {
        int row = 0;
        UserAlert alert = new UserAlert();
        alert.setContent(content);
        alert.setCreatetime(System.currentTimeMillis());
        alert.setExptime(seconds);
        alert.setStatus(0);
        alert.setUserId(userId);
        alert.setSeconds((long) ((seconds - System.currentTimeMillis()) / 1000L));
        save(alert);
        row++;
        return row;
    }

    @Override
    public List<UserAlert> getUserAlertList(Integer status) {
        return this.lambdaQuery().eq(UserAlert::getStatus, status).list();
    }

    /**
     * 用户提醒任务线程
     *
     * @throws IOException
     */
    @Override
    public boolean sendAlert() {
        List<UserAlert> alerts = getUserAlertList(0);
        if (alerts != null) {
            for (UserAlert alert : alerts) {
                // 提醒任务到达时间
                if (alert.getExptime() <= System.currentTimeMillis()) {
                    ImUser user = PGTalkUserCache.getImUser(alert.getUserId());
                    ImMessage message = msgFactory.alertMessage(alert, user);
                    producerManger.sendForwardAndStoreMsg(message, alert.getUserId());
                    alert.setStatus(1);
                    updateById(alert);
                }
            }
        }
        return true;
    }
}

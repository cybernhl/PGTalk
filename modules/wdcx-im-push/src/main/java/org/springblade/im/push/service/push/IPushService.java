package org.springblade.im.push.service.push;


import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 推送
 *
 * @author Tyd
 * @date 2021/03/16 15:37
 */
public interface IPushService {

    int GROUP_LIMIT = 1000;

    default boolean checkGroup2Single(int messageType) {
        switch (messageType) {
            case IMConstants.MSG_TYPE_RED_FINISHED:
            case IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE:
            case IMConstants.MSG_TYPE_TRANSFER_REC:
            case IMConstants.MSG_TYPE_TRANSFER_BACK:
            case IMConstants.MSG_TYPE_REDPACKET_BACK:
                return true;
            default:
                return false;
        }
    }

    default boolean checkSys2Multiplayer(int messageType) {
        switch (messageType) {
            case IMConstants.MSG_TYPE_GROUP_TRANS_AGREE:
            case IMConstants.MSG_TYPE_LIVE_OPEN_ROOM:
            case IMConstants.MSG_TYPE_LIVE_LIFE:
                return true;
            default:
                return false;
        }
    }

    default List<String[]> groupBy (List<String> list, int limit) {
        // 分批
        int times = 0;
        if (list.size() % limit == 0) {
            times = list.size() / limit;
        } else {
            times = (list.size() / limit) + 1;
        }

        List<String[]> targetList = new ArrayList<>(times);
        for (int i = 0; i < times; i++) {
            List<String> userList = new ArrayList<>();
            int first = i * limit;
            int last = (i + 1) * limit;
            for (int j = first; j < last && j < list.size(); j++) {
                userList.add(list.get(j));
            }
            targetList.add(userList.toArray(new String[0]));
        }
        return targetList;
    }

    default List<String> pushNotice(List<String> userIds, ImMessage message, Map<String, String> params) {
        boolean flag;
        switch (message.getFromType()) {
            case IMConstants.MSG_FROM_GROUP:
                flag = checkGroup2Single(message.getMessageType());
                if (flag) {
                    return singlePush(Func.toLong(userIds.get(0)), params);
                } else {
                    return multiplayerPush(userIds, params);
                }
            case IMConstants.MSG_FROM_SYS:
                flag = checkSys2Multiplayer(message.getMessageType());
                if (flag) {
                    return multiplayerPush(userIds, params);
                } else {
                    return singlePush(Func.toLong(userIds.get(0)), params);
                }
            case IMConstants.MSG_FROM_OFFICIAL:
            case IMConstants.MSG_FROM_ANNOUNCEMENT:
                return batchMultiplayerPush(userIds, params);
            default:
                return singlePush(Func.toLong(userIds.get(0)), params);
        }
    }

    List<String> singlePush(Long userId, Map<String, String> params);

    List<String> multiplayerPush(List<String> offlineUser, Map<String, String> params);

    List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params);

}

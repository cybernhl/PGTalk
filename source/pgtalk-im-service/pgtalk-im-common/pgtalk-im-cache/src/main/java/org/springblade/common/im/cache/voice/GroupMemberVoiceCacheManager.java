package org.springblade.common.im.cache.voice;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.im.cache.voice.model.GroupVoiceMemberInfo;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 群組語音緩存
 *
 * @author Tyd
 * @date 2022-12-07 15:44
 */
@Slf4j
@Component
public class GroupMemberVoiceCacheManager {

    @Autowired
    private BladeStringRedis bladeStringRedis;

    public static final String GROUP_VOICE_MEMBER = "GroupVoiceMember:";

    public void saveGroupVoiceMember(Long groupId, Long userId, int roleType, int joinCall) {
		bladeStringRedis.getHashOps().putIfAbsent(GROUP_VOICE_MEMBER + groupId, userId.toString(), Func.toJson(new GroupVoiceMemberInfo(userId, roleType, joinCall)));
	}

    public void updateGroupVoiceMemberByMute(Long groupId, Long userId, Integer mute) {
        String result = bladeStringRedis.hGet(GROUP_VOICE_MEMBER + groupId, userId.toString());
        if (Func.isBlank(result)) {
            return;
        }
        GroupVoiceMemberInfo groupVoiceMemberInfo = JsonUtil.parse(result, GroupVoiceMemberInfo.class);
        groupVoiceMemberInfo.setMute(mute);
        bladeStringRedis.hSet(GROUP_VOICE_MEMBER + groupId, userId.toString(), Func.toJson(groupVoiceMemberInfo));
    }

	public void updateGroupVoiceMemberByJoinCall(Long groupId, Long userId, Integer joinCall) {
		String result = bladeStringRedis.hGet(GROUP_VOICE_MEMBER + groupId, userId.toString());
		if (Func.isBlank(result)) {
            saveGroupVoiceMember(groupId, userId, 1, joinCall);
            return;
		}
		GroupVoiceMemberInfo groupVoiceMemberInfo = JsonUtil.parse(result, GroupVoiceMemberInfo.class);
		groupVoiceMemberInfo.setJoinCall(joinCall);
        if (joinCall == 1) {
            groupVoiceMemberInfo.setJoinTime(System.currentTimeMillis());
        }
		log.info("群組：{},用戶：{}, 加入頻道狀態：{}===={}", groupId, userId, joinCall, Func.toJson(groupVoiceMemberInfo));
		bladeStringRedis.hSet(GROUP_VOICE_MEMBER + groupId, userId.toString(), Func.toJson(groupVoiceMemberInfo));
	}

    public void delGroupVoiceMember(Long groupId, Long userId) {
        bladeStringRedis.hDel(GROUP_VOICE_MEMBER + groupId, userId.toString());
    }

    public void destroyGroupVoice(Long groupId) {
        bladeStringRedis.del(GROUP_VOICE_MEMBER + groupId);
    }

    public List<GroupVoiceMemberInfo> getGroupVoiceMemberList(Long groupId) {
        return bladeStringRedis.hVals(GROUP_VOICE_MEMBER + groupId)
                .stream().map(item -> JsonUtil.parse(item, GroupVoiceMemberInfo.class)).filter(item -> item.getJoinCall() == 1).collect(Collectors.toList());
    }
}

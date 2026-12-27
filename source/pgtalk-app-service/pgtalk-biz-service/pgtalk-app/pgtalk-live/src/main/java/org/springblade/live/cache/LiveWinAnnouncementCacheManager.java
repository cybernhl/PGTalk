package org.springblade.live.cache;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.live.model.vo.LiveWinAnnouncementMsgVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 直播中獎公告消息缓存类
 *
 * @author Tyd
 * @date 2021/01/19 11:28
 */
@Slf4j
@Component
public class LiveWinAnnouncementCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIVE_WIN_ANNOUNCEMENT_LIST = "LiveWinAnnouncementList";

	public void saveLiveWinAnnouncementMsg(LiveWinAnnouncementMsgVO msg) {
		bladeStringRedis.lPush(LIVE_WIN_ANNOUNCEMENT_LIST, Func.toJson(msg));
	}

	public void delLiveWinAnnouncementMsg(String msg) {
		bladeStringRedis.lRem(LIVE_WIN_ANNOUNCEMENT_LIST, 0, msg);
	}

	public List<String> getLiveWinAnnouncementList() {
		return bladeStringRedis.lRange(LIVE_WIN_ANNOUNCEMENT_LIST, 0, -1);
	}

}

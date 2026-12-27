package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.im.live.feign.IVoiceUserClient;
import org.springblade.im.service.IVoiceChatRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * Wallet Feign
 *
 * @author Chill
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class VoiceUserClient implements IVoiceUserClient {

	@Autowired
	private IVoiceChatRecordService recordService;

	@Override
	public void updateYesterdayIncome() {
		log.info("更新昨日收益开始");
		recordService.updateYesterdayIncome();
		log.info("更新昨日收益结束");
	}
}

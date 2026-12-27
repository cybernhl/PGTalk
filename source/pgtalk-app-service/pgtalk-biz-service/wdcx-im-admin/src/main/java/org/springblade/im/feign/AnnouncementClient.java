package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.feign.IAnnouncementClient;
import org.springblade.im.service.IAnnouncementMessageService;
import org.springblade.im.service.IAnnouncementService;
import org.springblade.im.service.IBroadcastMessageService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * Notice Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class AnnouncementClient implements IAnnouncementClient {

	private final IAnnouncementMessageService announcementMessageService;

	private final IAnnouncementService announcementService;

	private final IBroadcastMessageService broadcastMessageService;

	@Override
	public R doSendMsg(Long announcementId, Boolean publishFlag,Boolean isOfficial) {
		return announcementMessageService.doSendMsg(announcementId, publishFlag,isOfficial);
	}


	@Override
	public List<Announcement> getAnnouncementList(Integer publishFlag, Integer sendType, Integer status) {
		return announcementService.getAnnouncementList(publishFlag, sendType, status);
	}

	@Override
	public R sendBroadcastMessage() {
		return broadcastMessageService.sendAppointmentMessage();
	}
}

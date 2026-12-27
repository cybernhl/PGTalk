package org.springblade.im.service.impl;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.im.finance.entity.*;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.entity.LiveWithdraw;
import org.springblade.im.model.vo.SysNoticeVO;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.entity.UserRealAuth;
import org.springframework.stereotype.Service;

/**
 * @author Tyd
 * @date 2020/12/22 15:27
 */
@Service
@AllArgsConstructor
public class IndexServiceImpl implements IndexService {

	private final IWithdrawService withdrawService;

	private final IConsumerAppealRecordService consumerAppealRecordService;

	private final ILineRechargeRecordService lineRechargeRecordService;

	private final IUserPrizeExchangeRecordService userPrizeExchangeRecordService;

	private final IUserBankCardService userBankCardService;

	private final IUserRealAuthService userRealAuthService;

	private final ILiveUserService liveUserService;

	private final ILiveWithdrawService liveWithdrawService;

	private final IComplaintRecordService complaintRecordService;

	@Override
	public R sysNotice() {
		Integer withdrawCount = withdrawService.lambdaQuery().eq(Withdraw::getStatus, 0).count();
		Integer consumerAppealRecordCount = consumerAppealRecordService.lambdaQuery().eq(ConsumerAppealRecord::getStatus, 0).count();
		Integer lineRechargeRecordCount = lineRechargeRecordService.lambdaQuery().eq(LineRechargeRecord::getPayStatus, 1).eq(LineRechargeRecord::getStatus, 0).count();
		Integer userPrizeExchangeRecordCount = userPrizeExchangeRecordService.lambdaQuery().eq(UserPrizeExchangeRecord::getStatus, 0).count();
		Integer bankCardCount = userBankCardService.lambdaQuery().eq(UserBankCard::getStatus, 0).count();
		Integer userRealAuthCount = userRealAuthService.lambdaQuery().eq(UserRealAuth::getStatus, 0).count();
		Integer liveAuditCount = liveUserService.lambdaQuery().eq(LiveUser::getAuditStatus, 0).count();
		Integer liveWithdrawCount = liveWithdrawService.lambdaQuery().eq(LiveWithdraw::getStatus, ReviewStatus.ING).count();
		int[] complaintRecordCount = complaintRecordService.selectComplaintRecordCount();
		SysNoticeVO sysNoticeVO = new SysNoticeVO();
		sysNoticeVO.setWithdrawCount(withdrawCount);
		sysNoticeVO.setConsumerAppealRecordCount(consumerAppealRecordCount);
		sysNoticeVO.setLineRechargeRecordCount(lineRechargeRecordCount);
		sysNoticeVO.setUserPrizeExchangeRecordCount(userPrizeExchangeRecordCount);
		sysNoticeVO.setBankCardCount(bankCardCount);
		sysNoticeVO.setUserRealAuthCount(userRealAuthCount);
		sysNoticeVO.setLiveAuditCount(liveAuditCount);
		sysNoticeVO.setLiveWithdrawCount(liveWithdrawCount);
		sysNoticeVO.setLiveComplaint(complaintRecordCount[1]);
		sysNoticeVO.setCommonComplaint(complaintRecordCount[0]);
		return R.data(sysNoticeVO);
	}
}

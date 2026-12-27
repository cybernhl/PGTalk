package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import org.springblade.im.live.entity.VoiceChatReportData;
import org.springblade.im.live.enums.VoiceChatEventType;
import org.springblade.im.mapper.VoiceChatReportDataMapper;
import org.springblade.live.service.IVoiceChatReportDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 直播禁言 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-19
 */
@Service
public class VoiceChatReportDataServiceImpl extends ServiceImpl<VoiceChatReportDataMapper, VoiceChatReportData> implements IVoiceChatReportDataService {

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
	public VoiceChatReportData getVoiceChatReportData(Long userId) {
		return lambdaQuery().eq(VoiceChatReportData::getUserId,userId).last("limit 1").one();
	}

	@Override
	public void updateReportData(Long userId, VoiceChatEventType eventType,BigDecimal income) {
		asyncTaskExecutor.execute(() -> {
			try {
				VoiceChatReportData voiceChatReportData = getVoiceChatReportData(userId);
				if (voiceChatReportData == null) {
					voiceChatReportData = new VoiceChatReportData();
					voiceChatReportData.setUserId(userId);
					voiceChatReportData.setCreateTime(LocalDateTime.now());
					save(voiceChatReportData);
				}
				boolean success = false;
				switch (eventType) {
					case 浏览:
						success = updateViewingCount(userId);
						break;
					case 追踪:
					case 取消追踪:
						success = updateFansCount(userId, eventType);
						break;
					case 发起通話或視訊:
						success = updateTotalCount(userId);
						break;
					case 接通通話或視訊:
						success = updateConnectCount(userId);
						success = updateTotalIncome(userId,income);
						break;
					case 文字聊天:
						success = updateTotalIncome(userId,income);
					default:
						break;
				}
				if (!success) {
					log.error("数据更新失败");
				}
			} catch (Exception e) {
				log.error(e.getMessage(),e);
			}
		});
	}

	private boolean updateTotalIncome(Long userId, BigDecimal income) {
		if (income == null || income.compareTo(BigDecimal.ZERO) <= 0) {
			return true;
		}
		LambdaUpdateWrapper<VoiceChatReportData> updateWrapper = Wrappers.<VoiceChatReportData>lambdaUpdate().eq(VoiceChatReportData::getUserId, userId);
		updateWrapper.setSql("total_income = total_income + " + income);
		return update(updateWrapper);
	}

	private boolean updateTotalCount(Long userId) {
		LambdaUpdateWrapper<VoiceChatReportData> updateWrapper = Wrappers.<VoiceChatReportData>lambdaUpdate().eq(VoiceChatReportData::getUserId, userId);
		updateWrapper.setSql("total_count = total_count + 1");
		return update(updateWrapper);
	}

	private boolean updateConnectCount(Long userId) {
		LambdaUpdateWrapper<VoiceChatReportData> updateWrapper = Wrappers.<VoiceChatReportData>lambdaUpdate().eq(VoiceChatReportData::getUserId, userId);
		updateWrapper.setSql("connect_count = connect_count + 1");
		return update(updateWrapper);
	}

	private boolean updateFansCount(Long userId, VoiceChatEventType eventType) {
		LambdaUpdateWrapper<VoiceChatReportData> updateWrapper = Wrappers.<VoiceChatReportData>lambdaUpdate().eq(VoiceChatReportData::getUserId, userId);
		if (eventType == VoiceChatEventType.取消追踪) {
			updateWrapper.setSql("fans_count = fans_count - 1");
		} else if (eventType == VoiceChatEventType.追踪) {
			updateWrapper.setSql("fans_count = fans_count + 1");
		} else {
			return false;
		}
		return update(updateWrapper);
	}

	private boolean updateViewingCount(Long userId) {
		LambdaUpdateWrapper<VoiceChatReportData> updateWrapper = Wrappers.<VoiceChatReportData>lambdaUpdate().eq(VoiceChatReportData::getUserId, userId);
		updateWrapper.setSql("viewing_count = viewing_count + 1");
		return update(updateWrapper);
	}

}

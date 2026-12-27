package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.finance.service.TransferBankService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.entity.TransferBank;
import org.springblade.im.finance.vo.TransferBankVO;
import org.springblade.im.mapper.TransferBankMapper;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toCollection;

/**
 * <p>
 * 汇款银行卡管理 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-28
 */
@Service
public class TransferBankServiceImpl extends ServiceImpl<TransferBankMapper, TransferBank> implements TransferBankService {

	@Autowired
	private IAppUserClient appUserClient;

    @Override
    public Result<PgPage<Map<String,Object>>> getTransferBankList(Long userId, Integer bankType, int pageNo, int pageSize) {
        IPage<Map<String,Object>> page = new Page<>(pageNo, pageSize);
        return Result.createSuccessData(PgPage.of(this.pageMaps(page, Wrappers.<TransferBank>lambdaQuery()
                .select(TransferBank::getId, TransferBank::getBankName, TransferBank::getBankUrl, TransferBank::getRealAuth, TransferBank::getAccountType, TransferBank::getCardNo, TransferBank::getRemittanceLimit, TransferBank::getRemindDesc)
                .eq(TransferBank::getStatus, IsEnable.enabled.getCode())
				.eq(bankType != null,TransferBank::getBankType,bankType)
                .orderByAsc(TransferBank::getSort))));
    }

    @Override
	public Result<PgPage<TransferBankVO>> payTypeList(Long userId, Integer bankType, int pageNo, int pageSize) {
		LocalDateTime dateTime = LocalDateTime.now();
		// 月初
		LocalDateTime firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth()));
		// 月末
		LocalDateTime lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX);
		R<UserRealAuth> userRealAuthR = appUserClient.getUserRealAuth(userId);
		UserRealAuth userRealAuth = userRealAuthR.getData();
		boolean realAuth = false;
		if (userRealAuthR.isSuccess() && ReviewStatus.SUCCESS.getCode().equals(userRealAuth.getStatus())) {
			realAuth = true;
		}
		IPage<TransferBankVO> page = new Page<>(pageNo, pageSize);
		LambdaQueryWrapper<TransferBank> queryWrapper = Wrappers.<TransferBank>lambdaQuery()
			.select(TransferBank::getId, TransferBank::getBankName, TransferBank::getBankUrl, TransferBank::getRealAuth, TransferBank::getAccountType, TransferBank::getCardNo, TransferBank::getRemittanceLimit, TransferBank::getRemindDesc, TransferBank::getSort)
			.eq(TransferBank::getStatus, IsEnable.enabled.getCode())
			.eq(bankType != null, TransferBank::getBankType, bankType)
			.eq(!realAuth, TransferBank::getRealAuth, 0)
			.orderByAsc(TransferBank::getSort);
		List<TransferBankVO> transferBankList = baseMapper.getTransferBankList(page, queryWrapper, DateUtils.formatDateTime(firstDay), DateUtils.formatDateTime(lastDay));
		return Result.createSuccessData(PgPage.of(page.setRecords(deDuplication(transferBankList))));
	}

	/**
	 * 去重
	 * @param list
	 * @return
	 */
	private List<TransferBankVO> deDuplication(List<TransferBankVO> list) {
		// 实名认证优先
		List<TransferBankVO> transferBankList = list.stream().sorted(comparing(TransferBank::getRealAuth).reversed()).collect(Collectors.toList());

		// 去重
		List<TransferBankVO> collect = transferBankList.stream().collect(collectingAndThen(toCollection(() -> new TreeSet<>(comparing(TransferBank::getCardNo))), ArrayList::new));

		// 重新排序
		return collect.stream().sorted(comparing(TransferBank::getSort)).collect(Collectors.toList());
	}

    @Override
    public Result getMaxRemittanceLimit() {
        return Result.createSuccessData(this.listMaps(Wrappers.<TransferBank>query().select("real_auth as realAuth", "MAX(remittance_limit) as remittanceLimit").lambda() .eq(TransferBank::getStatus, IsEnable.enabled.getCode()).groupBy(TransferBank::getRealAuth)));
    }
}

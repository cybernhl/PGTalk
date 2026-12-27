package org.springblade.user.feign;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.dto.RandomUserDTO;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.*;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.user.vo.AppRegionVO;
import org.springblade.user.model.vo.BusinessCategoryInfoVO;
import org.springblade.user.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * app用户
 *
 * @author Tyd
 * @date 2020/07/15 11:10
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class AppUserClient implements IAppUserClient {

	@Autowired
	private LoginService loginService;

	@Autowired
	private UserService userService;

	@Autowired
	private TopService topService;

	@Autowired
	private UserSettingService userSettingService;

	@Autowired
	private BusinessService businessService;

	@Autowired
	private UserPayService userPayService;

	@Autowired
	private UserBankCardService userBankCardService;

	@Autowired
	private UserRealAuthService userRealAuthService;

	@Autowired
	private SmsService smsService;

	@Autowired
	private IUserCreditCardService userCreditCardService;

	@Autowired
	private BusinessCategoryService businessCategoryService;

	@Override
	public R login(LoginDTO loginDTO) {
		String ip = WebUtil.getIP();
		Result result = loginService.doLogin(loginDTO.getAccount(), loginDTO.getPassword(), ip, loginDTO.getDevice(), loginDTO.getNationalCode(), loginDTO.getUuid(), loginDTO.getLang());
		return R.data(result.getCode(), result.getData(), result.getMsg());
	}

	@Override
	public R<ImUser> getImUser(Long userId) {
		ImUser user = userService.getById(userId);
		if (Func.isEmpty(user) || YesNoEnum.是.getCode().equals(user.getIsdelete())) {
			return R.fail("用户不存在");
		}
		return R.data(user);
	}

	@Override
	public R deleteTop(long userId, long destId, int destType) {
		return R.status(topService.deleteTop(userId, destId, destType) > 0);
	}

	@Override
	public R updateUser(ImUser user) {
		return R.status(userService.updateById(user));
	}

	@Override
	public R<BladePage<Map<String, Object>>> getUserMap(String ids, Integer pageNo) {
		IPage page = new Page(pageNo, 5);
		return R.data(BladePage.of(userService.pageMaps(page,
			Wrappers.<ImUser>query()
				.select("id as userId", "name", "headUrl")
				.in("id", Func.toLongList(ids)))));
	}

	@Override
	public R<UserSetting> getUserSetting(Long userId) {
		return R.data(userSettingService.getUserSetting(userId));
	}

	@Override
	public R<Business> getBusinessByUserId(Long userId, Integer status) {
		Business business = businessService.getBusinessByUserId(userId, status);
		if (Func.isEmpty(business)) {
			return R.fail("商家不存在");
		}
		return R.data(business);
	}

	@Override
	public R validatePayPwd(Long userId, String payPwd) {
		Result result = userPayService.validatePayPwd(userId, payPwd);
		if (result.isSuccess()) {
			return R.status(true);
		}
		return R.fail(result.getCode(), result.getMsg());
	}

	@Override
	public R<List<UserBankCard>> getUserBankCardList(Long userId) {
		return R.data(userBankCardService.getUserBankCardList(userId));
	}

	@Override
	public R<UserBankCard> getBankCard(Long userId, String cardNo) {
		UserBankCard bankCard = userBankCardService.getBankCard(userId, cardNo);
		if (Func.isEmpty(bankCard)) {
			return R.fail("银行卡不存在");
		}
		return R.data(bankCard);
	}

	@Override
	public R<UserRealAuth> getUserRealAuth(Long userId) {
		UserRealAuth userRealAuth = userRealAuthService.getUserRealAuth(userId);
		if (Func.isEmpty(userRealAuth)) {
			return R.fail("实名认证信息不存在");
		}
		return R.data(userRealAuth);
	}

	@Override
	public R sendRemittanceNotice() {
		smsService.sendRemittanceNotice();
		return R.status(true);
	}

	@Override
	public R<ImUser> findUserByPhone(String mobile) {
		return R.data(userService.findUserByPhone(mobile));
	}

    @Override
    public R<List<ImUser>> batchGetUserInfo(List<String> userIdList) throws ExecutionException, InterruptedException {
		return R.data(userService.batchGetUserInfo(userIdList));
    }

	@Override
	public R<List<Map<String, Object>>> getBusinessPage(String name, Set<String> memberIdList, Integer pageNo) {
		return R.data(businessService.getBusinessPage(name, memberIdList, pageNo));
	}

	@Override
	public R<BladePage<Map<String, Object>>> getMerchantList(NearbyBusinessSearchDTO nearbyBusinessSearchDTO) {
		return R.data(BladePage.of(businessService.merchantOpenApi(nearbyBusinessSearchDTO)));
	}

	@Override
	public R<UserCreditCard> getCreditCard(Long userId, Long creditCardId) {
		UserCreditCard creditCard = userCreditCardService.getCreditCard(userId, creditCardId);
		if (Func.isEmpty(creditCard)) {
			return R.fail("信用卡信息不存在");
		}
		return R.data(creditCard);
	}

	@Override
	public R<Boolean> isExistDelete(String mobile) {
		return R.data(userService.isExistDelete(mobile));
	}

	@Override
	public R<Boolean> getUserPhone(Long userId) {
		return R.data(userService.getUserPhone(userId));
	}

	@Override
	public R<UserSetting> getUserSettingById(Long userId) {
		return R.data(userSettingService.getUserSetting(userId));
	}

	@Override
	public R<Map<String, String>> getBusinessCategoryList() {
		List<BusinessCategoryInfoVO> businessCategoryList = businessCategoryService.getBusinessCategoryList();
		return R.data(businessCategoryList.stream().collect(Collectors.toMap(k -> k.getCateId().toString(), BusinessCategoryInfoVO::getCateName)));
	}

	@Override
	public R<List<ImUser>> getRandomUserList(RandomUserDTO dto) {
		return R.data(userService.getRandomUserList(dto));
	}

	@Override
	public R updateRandomUserInfo() {
		userService.updateRandomUserInfo();
		return R.status(true);
	}


	@Override
	public R<Boolean> isExistCreditCard(Long userId, String cardNo) {
		return R.data(userCreditCardService.isExistCreditCard(userId, cardNo));
	}
	@Override
	public R<Map<String, Object>> saveUserCreditCard(Long userId, UserCreditCardDTO userCreditCard) {
		Result<Map<String, Object>> result = userCreditCardService.saveUserCreditCard(userId, userCreditCard);
		if (result.isSuccess()) {
			return R.data(result.getData());
		}
		return R.fail(result.getMsg());
	}

	@Override
	public R<List<AppRegionVO>> appRegion() {
		return R.data(businessService.appRegion().getData());
	}
}

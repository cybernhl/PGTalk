package org.springblade.im.feign;

import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.ILiveAgentService;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserRole;
import org.springblade.im.user.enums.UserRoleType;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.im.service.IUserRoleService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.feign.ILoginClient;
import org.springblade.im.user.vo.AppUserInfo;
import org.springblade.system.cache.SysCache;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录相关
 *
 * @author Tyd
 * @date 2021/03/23 11:44
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class LoginClient implements ILoginClient {

	private IUserService userService;

	private IUserRoleService userRoleService;

	private ILiveAgentService liveAgentService;

	private IBusinessService businessService;

	@Override
	public R<AppUserInfo> login(LoginDTO loginDTO) {
		String nationalCode = loginDTO.getNationalCode();
		String account = loginDTO.getAccount().replaceFirst("^0*", "");
		String password = loginDTO.getPassword();
		ImUser user = userService.findByMobile(nationalCode, account);
		if (Func.isEmpty(user)) {
			return R.fail("用戶不存在");
		}
		if (!PasswordUtil.check(password, user.getPwd(), user.getSalt())) {
			return R.fail("密碼錯誤");
		}
		String userType = loginDTO.getUserType();
		if (UserRoleType.MERCHANT.getName().equals(userType)) {
			if (YesNoEnum.否.getCode().equals(user.getIsBusiness())) {
				return R.fail("非商家無法登陸");
			}
		}
		if (UserRoleType.LIVE_AGENT.getName().equals(userType) || UserRoleType.BUSINESS_AGENT.getName().equals(userType)) {
			List<LiveAgent> list = liveAgentService.lambdaQuery().eq(LiveAgent::getUserId, user.getId()).eq(LiveAgent::getStatus, IsEnable.enabled.getCode()).list();
			if (list.size() == 0) {
				return R.fail("非代理商無法登陸");
			}
		}
		AppUserInfo appUserInfo = new AppUserInfo();
		appUserInfo.setUser(user);
		List<UserRole> userRole = userRoleService.getUserRoleList(user.getId());
		if (userRole.size() > 0) {
			Set<String> roleIds = userRole.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
			Set<String> resultRoles = Sets.newHashSet();
			for (String roleId : roleIds) {
				String roleName = SysCache.getRoleName(Func.toLong(roleId));
				if (UserRoleType.LIVE_AGENT.getName().equals(userType) && (Func.equals("播主代理商", roleName) || Func.equals("聲聊代理商", roleName))) {
					resultRoles.add(roleId);
				}
				if (UserRoleType.MERCHANT.getName().equals(userType) && (Func.equals("商家", roleName) || Func.equals("財務", roleName))) {
					resultRoles.add(roleId);
				}
				if (UserRoleType.BUSINESS_AGENT.getName().equals(userType) && (Func.equals("商家代理商", roleName))) {
					resultRoles.add(roleId);
				}
			}
			String ids = Func.join(resultRoles);
			appUserInfo.setRoles(SysCache.getRoleAliases(ids));
			appUserInfo.setRoleId(ids);
		}
		return R.data(appUserInfo);
	}
}

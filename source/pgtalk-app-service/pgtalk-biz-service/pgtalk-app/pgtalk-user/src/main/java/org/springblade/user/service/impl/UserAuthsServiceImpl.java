package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.vo.AppUserVO;
import org.springblade.common.utils.UserIdUtil;
import org.springblade.im.mapper.UserAuthsMapper;
import org.springblade.im.third.enums.ThirdAuthType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.user.config.server.ServerProperties;
import org.springblade.user.service.UserAuthsService;
import org.springblade.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class UserAuthsServiceImpl extends ServiceImpl<UserAuthsMapper, UserAuths> implements UserAuthsService {

    @Autowired
    private UserService userService;

	@Autowired
	private ServerProperties serverProperties;

    /***
     * 查询第三方登录信息
     * @param uId
     * @return
     */
    @Override
    @Transactional
    public Map<String, Object> getUserAuthsInfo(String uId, HttpServletRequest request, int device, String type) {
        Map<String, Object> result = new HashMap<String, Object>();
        UserAuths userAuthsInfo = findUserAuthsByTypeAndIdentifier(type, uId);
        if (userAuthsInfo != null) {
            result.put("imServerUrl", serverProperties.getImServiceUrl());
            result.put("token", UserIdUtil.encrypt(userAuthsInfo.getUserId().toString()));
            ImUser user = PGTalkUserCache.getImUser(userAuthsInfo.getUserId());
            result.put("mobile", user.getMobile());
        } else {
            result = null;
        }
        return result;
    }

    /***
     * 新增第三方用户信息
     * @param user
     * @return
     */
    @Override
    public Map<String, Object> addUserInfo(ImUser user, String type, String identifier, HttpServletRequest request, int device) {
        Map<String, Object> result = new HashMap<String, Object>();
        user.setIsOnline(0);
        user.setCreateTime(System.currentTimeMillis());
        user.setStatus(1);
        user.setNeedAuth(1);
        user.setNewNotification(0);
        user.setSearchMobile(1);
        user.setName(user.getNickName());
        user.setIsAuth(0);
        userService.save(user);
        UserAuths userAuths = getUserAuth(identifier, type);
        userAuths.setUserId(user.getId());
        updateById(userAuths);
        result.put("imServerUrl", serverProperties.getImServiceUrl());
        result.put("token", UserIdUtil.encrypt(user.getId().toString()));
        return result;
    }

    @Override
    public Map<String, Object> getUserOtherStatus(Long userId) {
        Map<String, Object> res = new HashMap<>();
        res.put("has_qq", "0");
        res.put("has_wexin", "0");
        res.put("has_weibo", "0");
        res.put("has_jz", "0");
        res.put("has_fbs", "0");
        res.put("has_dw", "0");


        List<UserAuths> list = this.lambdaQuery().eq(UserAuths::getUserId, userId).list();
        for (UserAuths imUserAuths : list) {
            if (imUserAuths.getType() != null) {
                if (imUserAuths.getType().compareToIgnoreCase("qq") == 0) {
                    res.put("has_qq", "1");
                } else if (imUserAuths.getType().compareToIgnoreCase("wexin") == 0) {
                    res.put("has_wexin", "1");
                } else if (imUserAuths.getType().compareToIgnoreCase("weibo") == 0) {
                    res.put("has_weibo", "1");
                } else if (imUserAuths.getType().compareToIgnoreCase("jz") == 0) {
                    res.put("has_jz", "1");
                } else if (imUserAuths.getType().compareToIgnoreCase("fbs") == 0) {
                    res.put("has_fbs", "1");
                } else if (imUserAuths.getType().compareToIgnoreCase(ThirdAuthType.dw.name()) == 0) {
                    res.put("has_dw", "1");
                }

            }
        }
        return res;
    }

    @Override
	public AppUserVO getUserOtherStatus(Long userId, AppUserVO userVO) {
		userVO.setHas_qq(0);
		userVO.setHas_wexin(0);
		userVO.setHas_weibo(0);
		userVO.setHas_jz(0);
		userVO.setHas_fbs(0);
		userVO.setHas_dw(0);
		List<UserAuths> list = this.lambdaQuery().eq(UserAuths::getUserId, userId).list();
		for (UserAuths imUserAuths : list) {
			if (imUserAuths.getType() != null) {
				if (imUserAuths.getType().compareToIgnoreCase("qq") == 0) {
					userVO.setHas_qq(1);
				} else if (imUserAuths.getType().compareToIgnoreCase("wexin") == 0) {
					userVO.setHas_wexin(1);
				} else if (imUserAuths.getType().compareToIgnoreCase("weibo") == 0) {
					userVO.setHas_weibo(1);
				} else if (imUserAuths.getType().compareToIgnoreCase("jz") == 0) {
					userVO.setHas_jz(1);
				} else if (imUserAuths.getType().compareToIgnoreCase("fbs") == 0) {
					userVO.setHas_fbs(1);
				} else if (imUserAuths.getType().compareToIgnoreCase(ThirdAuthType.dw.name()) == 0) {
					userVO.setHas_dw(1);
				}

			}
		}
		return userVO;
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
    public boolean removeAuthsInfo(Long userId, String type) {
        UserAuths auths = findUserAuthsByUserIdAndType(userId, type);
        if (auths != null) {
            return removeById(auths);
        } else {
            return false;
        }
    }

    @Override
    @Transactional
    public synchronized UserAuths getUserAuth(String openid, String type) {
        UserAuths auths = findUserAuthsByTypeAndIdentifier(type, openid);
        if (auths == null) {
            auths = new UserAuths();
            auths.setIdentifier(openid);
            auths.setType(type);
            save(auths);
        }
        return auths;
    }

    @Override
    public UserAuths findUserAuthsByTypeAndIdentifier(String type, String uId) {
		return this.lambdaQuery().eq(UserAuths::getIdentifier, uId).eq(UserAuths::getType, type).one();
    }

    @Override
    public UserAuths findUserAuthsByUserIdAndType(long userId, String type) {
		return this.lambdaQuery().eq(UserAuths::getUserId, userId).eq(UserAuths::getType, type).one();
    }

    @Override
	@Transactional(rollbackFor = Exception.class)
    public Boolean bindUserAuth(Long userId, String type, String uid, String account, String extendData) {
        UserAuths auths = new UserAuths();
        auths.setUserId(userId);
        auths.setType(type);
        auths.setIdentifier(uid);
        auths.setAccount(account);
        auths.setBindTime(LocalDateTime.now());
        auths.setExtendData(extendData);
        return this.save(auths);
    }
}

package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.vo.AppUserVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAuths;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface UserAuthsService extends IService<UserAuths> {

    Map<String, Object> getUserAuthsInfo(String uId, HttpServletRequest request, int device, String type) throws IOException;

    Map<String, Object> addUserInfo(ImUser user, String type, String identifier, HttpServletRequest request, int device);

    Map<String, Object> getUserOtherStatus(Long userId);

    AppUserVO getUserOtherStatus(Long userId, AppUserVO userVO);

    boolean removeAuthsInfo(Long userId, String type);

    UserAuths getUserAuth(String openid, String type);

	UserAuths findUserAuthsByTypeAndIdentifier(String type, String uId);

	UserAuths findUserAuthsByUserIdAndType(long userId, String type);

    Boolean bindUserAuth(Long userId, String type, String uid, String account, String extendData);
}

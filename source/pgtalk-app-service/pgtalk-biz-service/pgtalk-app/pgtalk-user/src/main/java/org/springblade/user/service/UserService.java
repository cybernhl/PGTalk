package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.RandomUserDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.user.model.dto.UserSearchDTO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * <p>
 * 基础用户 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface UserService extends IService<ImUser> {

	ImUser updateProfile(String userId, String nickName, String city, String province, String name, String sign,
                       String sex, String district,String mail,String phoneCode);

    List<ImUser> batchGetUserInfo(List<String> list) throws ExecutionException, InterruptedException;

	ImUser findUserByPhone (String phone);

    List<Map<String, Object>> getUserList(String userId, String mobile, String nationalCode);

    boolean updateFeedBackImage(long userId, String imgUrl);

    /**
     * 找回密码
     * @param mobile
     * @param pwd
     * @param validateNum
     * @param nationalCode
     * @return
     */
    Result findPwd(String mobile, String pwd, String validateNum, String nationalCode);

    /**
     * 生成推荐分享链接
     * @param userId
     * @return
     */
    Result createRecommendUrl(Long userId);

    /**
     * 设置推荐人
     * @param userId
     * @param referrerUserId
     * @return
     */
    Result setReferrer(ImUser userId, Long referrerUserId);

    Result lifeUserSearch(Long userId, UserSearchDTO dto);

    Object getFeedBackImage(Long userId);

	List<Map<String, Object>> getOfficialAccount(Long userId);

    boolean isExistDelete(String mobile);

	boolean accountLogout(Long userId,String pwd);

	boolean getUserPhone(Long userId);

    List<ImUser> getRandomUserList(RandomUserDTO dto);

	void updateRandomUserInfo();
}

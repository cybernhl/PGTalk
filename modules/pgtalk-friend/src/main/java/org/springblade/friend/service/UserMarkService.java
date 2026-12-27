package org.springblade.friend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.friend.entity.UserMark;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
public interface UserMarkService extends IService<UserMark> {

    UserMark addMark(Long userId, String markName) throws Exception;

    UserMark updateMark(Long userId, Long markId, String markName);

    List<Map<String, Object>> userMarks(Long userId);
}

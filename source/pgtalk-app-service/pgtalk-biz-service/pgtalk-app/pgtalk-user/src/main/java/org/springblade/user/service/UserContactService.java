package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.UserContact;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户导入的通讯录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface UserContactService extends IService<UserContact> {

    List<Map<String, Object>> myContact(long userId);

    int importContact(long userId, String contact) throws IOException;
}

package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.UserBehaviorLogMapper;
import org.springblade.im.user.entity.UserBehaviorLog;
import org.springblade.user.service.UserBehaviorLogService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户行为日志 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-28
 */
@Service
public class UserBehaviorLogServiceImpl extends ServiceImpl<UserBehaviorLogMapper, UserBehaviorLog> implements UserBehaviorLogService {

}

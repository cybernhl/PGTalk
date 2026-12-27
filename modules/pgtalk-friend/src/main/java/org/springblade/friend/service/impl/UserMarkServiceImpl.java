package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.friend.service.UserMarkService;
import org.springblade.im.friend.entity.UserMark;
import org.springblade.im.mapper.UserMarkMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class UserMarkServiceImpl extends ServiceImpl<UserMarkMapper, UserMark> implements UserMarkService {

    public UserMark getUserMark(Long userId, String markName) {
        return baseMapper.selectOne(new QueryWrapper<>(new UserMark().setUserId(userId).setMarkName(markName)));
    }

    /**
     * 添加用户标签
     *
     * @param userId
     * @param markName
     */
    @Override
    public UserMark addMark(Long userId, String markName) throws Exception {
        UserMark userMark = getUserMark(userId, markName);
        if (userMark == null) {
            userMark = new UserMark();
            userMark.setMarkName(markName);
            userMark.setUserId(userId);
        }
        userMark.setIsDelete(false);
        userMark.setSort(0);
        userMark.setCreateTime(System.currentTimeMillis());
        saveOrUpdate(userMark);
        return userMark;
    }

    @Override
    public UserMark updateMark(Long userId, Long markId, String markName) {
        UserMark userMark = getById(markId);
        userMark.setMarkName(markName);
        updateById(userMark);
        return userMark;
    }


    /**
     * // TODO 待优化
     * 获取用户所有标签
     *
     * @param userId
     * @return
     */
    @Override
    public List<Map<String, Object>> userMarks(Long userId) {
        List<Map<String, Object>> list = baseMapper.selectUserMarkList(userId);
        for (Map<String, Object> map : list) {
            long markId = map.get("markId") != null ? new Long(map.get("markId").toString()) : 0;
            List<Map<String, Object>> users = new ArrayList<>();
            if (markId > 0) {
                users = baseMapper.selectMarkUser(userId, markId);
            }
            map.put("users", users);
        }
        return list;
    }


}

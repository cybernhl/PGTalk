package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.operation.entity.NoticeUser;

/**
 * <p>
 * 公告-用户已读标记表 Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface NoticeUserMapper extends BaseMapper<NoticeUser> {

    NoticeUser selectNoticeUser(@Param("userId") Long userId,@Param("noticeId") Long noticeId);


}

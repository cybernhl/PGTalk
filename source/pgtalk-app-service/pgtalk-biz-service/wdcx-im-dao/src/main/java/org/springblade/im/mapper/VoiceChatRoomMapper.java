package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.live.entity.VoiceChatRoom;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.live.vo.VoiceUserVo;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author azx
 * @since 2021-03-27
 */
public interface VoiceChatRoomMapper extends BaseMapper<VoiceChatRoom> {

    List<VoiceChatUserAppVO> selectVoiceRecord(IPage<?> page, @Param("userId") Long userId);

}

package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author azx
 * @since 2021-03-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_voice_chat_fans")
public class VoiceChatFans extends Model<VoiceChatFans> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 声聊用户Id
     */
    private Long voiceChatUserId;

    /**
     * 粉丝Id
     */
    private Long fansUserId;

    /**
     * 关注时间
     */
    private LocalDateTime subscribeTime;

    /**
     * 0: 取消关注，1：关注
     */
    private Boolean isSubscribe;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

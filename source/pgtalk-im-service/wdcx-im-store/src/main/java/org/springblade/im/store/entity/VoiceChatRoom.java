package org.springblade.im.store.entity;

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
 * @since 2021-03-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_voice_chat_room")
public class VoiceChatRoom extends Model<VoiceChatRoom> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 主播id
     */
    private Long voiceUserId;

    /**
     * 用户Id
     */
    private Long userId;

    /**
     * 订单创建时间
     */
    private LocalDateTime updateTime;

    /**
     * 订单号
     */
    private String orderNumber;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

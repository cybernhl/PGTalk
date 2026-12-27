package org.springblade.im.feed.entity;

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
 * @since 2021-03-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_feed_fans")
public class FeedFans extends Model<FeedFans> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 朋友圈用户Id
     */
    private Long feedUserId;

    /**
     * 粉丝Id
     */
    private Long fansUserId;

    /**
     * 关注时间
     */
    private LocalDateTime subscribeTime;

    /**
     * 0:取消追蹤  1：預設追蹤  2：開啓推播通知
     */
    private Integer isSubscribe;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

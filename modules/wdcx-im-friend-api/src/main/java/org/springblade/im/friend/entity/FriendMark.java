package org.springblade.im.friend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_friend_mark")
public class FriendMark extends Model<FriendMark> {

    private static final long serialVersionUID = 1L;

    /**
     * 好友标签列表
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("userId")
    private Long userId;

    @TableField("friendId")
    private Long friendId;

    @TableField("markId")
    private Long markId;

    @TableField("createTime")
    private Long createTime;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

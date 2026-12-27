package org.springblade.im.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
 * @since 2020-11-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_top")
@ApiModel(value = "Top对象", description = "聊天置顶")
public class Top extends Model<Top> {

    private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "记录ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

	@ApiModelProperty(value = "用户Id")
    @TableField("userId")
    private Long userId;

	@ApiModelProperty(value = "置顶类型")
    @TableField("destType")
    private Integer destType;

	@ApiModelProperty(value = "置顶Id")
    @TableField("destId")
    private Long destId;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

package org.springblade.im.operation.entity;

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
 * @since 2020-11-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_sys_config")
public class SysConfig extends Model<SysConfig> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String key;

    private String value;

    /**
     * 启用状态
     */
    private Integer status;

    /**
     * 描述
     */
    private String desc;

    @TableField("groupId")
    private String groupId;

    /**
     * 输入类型 0 文本 1  单选  2  文本域
     */
    @TableField("inputType")
    private Integer inputType;

    /**
     * 参数配置数据
     */
    @TableField("inputValue")
    private String inputValue;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

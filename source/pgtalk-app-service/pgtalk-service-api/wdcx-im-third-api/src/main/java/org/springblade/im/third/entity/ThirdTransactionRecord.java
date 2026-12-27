package org.springblade.im.third.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 第三方交易记录
 * </p>
 *
 * @author azx
 * @since 2021-04-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_third_transaction_record")
public class ThirdTransactionRecord extends Model<ThirdTransactionRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private String id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 交易描述
     */
    private String description;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 商户ID
     */
    private String mchId;

    /**
     * 商户名
     */
    private String mchName;

    /**
     * 交易属性 1 收入 -1 支出
     */
    private Integer tradeType;

    /**
     * 交易订单号
     */
    private String transactionId;

	/**
	 * 附加数据
	 */
	private String attach;

	/**
	 * 钱包类型
	 */
	private Integer walletType;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}

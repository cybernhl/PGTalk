package org.springblade.im.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 系統通知
 *
 * @author Tyd
 * @date 2020/08/03 16:38
 */
@Data
@ApiModel(description = "系統通知")
public class SysNoticeVO implements Serializable {

	@ApiModelProperty("提現通知")
	private Integer withdrawCount;

	@ApiModelProperty("消费申诉通知")
	private Integer consumerAppealRecordCount;

	@ApiModelProperty("汇款通知")
	private Integer lineRechargeRecordCount;

	@ApiModelProperty("兑换通知")
	private Integer userPrizeExchangeRecordCount;

	@ApiModelProperty("银行卡通知")
	private Integer bankCardCount;

	@ApiModelProperty("实名认证通知")
	private Integer userRealAuthCount;

	@ApiModelProperty("主播审核通知")
	private Integer liveAuditCount;

	@ApiModelProperty("直播提现通知")
	private Integer liveWithdrawCount;

	@ApiModelProperty("直播检举")
	private Integer liveComplaint;

	@ApiModelProperty("普通检举")
	private Integer commonComplaint;

}

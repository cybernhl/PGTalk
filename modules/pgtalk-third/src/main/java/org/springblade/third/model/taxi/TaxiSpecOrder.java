package org.springblade.third.model.taxi;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 特殊需求
 *
 * @author Tyd
 * @date 2021/12/07 11:27
 */
@Data
@Accessors(chain = true)
public class TaxiSpecOrder implements Serializable {

	@JSONField(name="Trunk")
	@ApiModelProperty("行李箱")
	private boolean Trunk;
	@JSONField(name="Pet")
	@ApiModelProperty("攜帶寵物")
	private boolean Pet;
	@JSONField(name="WheelChair")
	@ApiModelProperty("攜帶輪椅")
	private boolean WheelChair;
	@JSONField(name="VIP")
	@ApiModelProperty("貴賓車")
	private boolean VIP;
	@JSONField(name="DeliverGoods")
	@ApiModelProperty("代送貨")
	private boolean DeliverGoods;
	@JSONField(name="MoveHouse")
	@ApiModelProperty("微搬家")
	private boolean MoveHouse;
	@JSONField(name="DriveAgent")
	@ApiModelProperty("代理駕駛")
	private boolean DriveAgent;
	@JSONField(name="WomenDriver")
	@ApiModelProperty("女性駕駛")
	private boolean WomenDriver;
	@JSONField(name="ElectricalConn")
	@ApiModelProperty("代接電")
	private boolean ElectricalConn;
	@JSONField(name="Coupon")
	@ApiModelProperty("酬賓券")
	private boolean Coupon;
	@JSONField(name="AirportDropOff")
	@ApiModelProperty("機場送機")
	private boolean AirportDropOff;
	@JSONField(name="BabyTeam")
	@ApiModelProperty("寶寶車組")
	private boolean BabyTeam;
	@JSONField(name="PhoneCharging")
	@ApiModelProperty("手機充電服務")
	private boolean PhoneCharging;
	@JSONField(name="ResponseNoCar")
	@ApiModelProperty("要求中心直接回覆無車")
	private boolean ResponseNoCar;
	@JSONField(name="MemoNeedAssist")
	@ApiModelProperty("需協助上車")
	private boolean MemoNeedAssist;
	@JSONField(name="MemoNoRouteSpecified")
	@ApiModelProperty("沒有指定路線")
	private boolean MemoNoRouteSpecified;
	@JSONField(name="MemoUseNavigation")
	@ApiModelProperty("請用導航")
	private boolean MemoUseNavigation;
	@JSONField(name="MemoNoChat")
	@ApiModelProperty("不要聊天")
	private boolean MemoNoChat;
}

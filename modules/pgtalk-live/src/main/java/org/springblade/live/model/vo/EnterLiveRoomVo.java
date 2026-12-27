package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 房间已结束
 *
 * @author Tyd
 * @date 2021/01/26 10:17
 */
@Accessors(chain = true)
@Getter
@Setter
public class EnterLiveRoomVo {

    @ApiModelProperty(value = "是否禁言")
    private int isMute;

    @ApiModelProperty(value = "主播头像")
    private String headUrl;

    @ApiModelProperty(value = "昵称")
    private String nickname;

    @ApiModelProperty(value = "是否关注")
    private int subscribe;

    @ApiModelProperty(value = "主播ID")
    private Long userId;

    @ApiModelProperty(value = "rtcToken")
    private String rtcToken;

    @ApiModelProperty(value = "rtmToken")
    private String rtmToken;

    @ApiModelProperty(value = "房间标题")
    private String title;

    @ApiModelProperty(value = "直播房间记录Id")
    private long liveRecordId;

    @ApiModelProperty(value = "观众数量")
    private Long viewerCount;

    @ApiModelProperty(value = "背景")
    private String bgImg;

    @ApiModelProperty(value = "房间类型")
    private Integer roomType;

    @ApiModelProperty(value = "直播带货地址")
    private String buyUrl;

    @ApiModelProperty(value = "商品封面")
    private String goodImg;

	@ApiModelProperty(value = "直播状态 1 正在直播中 0 直播已结束")
	private Integer liveStatus;

	@ApiModelProperty(value = "房间状态 1 ： 主播在频道内， 0 主播不在频道内")
	private Integer roomStatus;

	@ApiModelProperty(value = "上次开播时间")
	private String lastLiveTime;

	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;

	@ApiModelProperty(value = "用戶角色 0 普通用戶 1 小幫手")
	private Integer userRole;

	@ApiModelProperty(value = "開播時間")
	private String openLiveTime;

	@ApiModelProperty("小幫手上限")
	private Integer helperLimit;

	@ApiModelProperty("直播間中獎公告消息")
	private List<LiveWinAnnouncementMsgVO> liveWinAnnouncementList;
}

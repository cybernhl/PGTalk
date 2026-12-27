package org.springblade.im.live.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 消息體
 *
 * @author Tyd
 * @date 2021/11/22 10:36
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class AgoraMessagePayload implements Serializable {

	/**
	 * currencyType : 1
	 * giftId :
	 * giftName :
	 * giftPrice :
	 * gitType : 0
	 * gitUrl :
	 * headUrl : http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg
	 * isOfficialStar : 0
	 * message : 还好还好哈
	 * num : 0
	 * state : 0
	 * type : 1
	 * userId : 10000011
	 * userName : 噠噠噠
	 */

	private int currencyType;
	private String giftId;
	private String giftName;
	private String giftPrice;
	private int gitType;
	private String gitUrl;
	private String headUrl;
	private int isOfficialStar;
	// 用戶角色 0 普通用戶 1 小幫手
	private int userRole;
	private String message;
	private int num;
	private int state;
	// 0 系統消息 1 普通消息 2 禮物消息 3 踢人 4 禁言 5 解除禁言 6 點讚 7 關注 8 設定小幫手 9 取消小幫手 10 隨機禮物大獎
	private int type;
	private long userId;
	private String userName;
}

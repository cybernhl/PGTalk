package org.springblade.im.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 聲網歷史消息
 *
 * @author Tyd
 * @date 2021/11/17 17:05
 */
@NoArgsConstructor
@Data
public class AgoraMessageHistoryVO implements Serializable {


	/**
	 * code : ok
	 * messages : [{"dst":"Live_10000011","message_type":"group_message","ms":1637027056776,"payload":"{\"currencyType\":1,\"giftId\":\"\",\"giftName\":\"\",\"giftPrice\":\"\",\"gitType\":0,\"gitUrl\":\"\",\"headUrl\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg\",\"isOfficialStar\":0,\"message\":\"还好还好哈\",\"num\":0,\"state\":0,\"type\":1,\"userId\":\"10000011\",\"userName\":\"噠噠噠\"}","src":"Live_10000011"},{"dst":"Live_10000011","message_type":"group_message","ms":1637027060730,"payload":"{\"currencyType\":1,\"giftId\":\"\",\"giftName\":\"\",\"giftPrice\":\"\",\"gitType\":0,\"gitUrl\":\"\",\"headUrl\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg\",\"isOfficialStar\":0,\"message\":\"也许下一站\",\"num\":0,\"state\":0,\"type\":1,\"userId\":\"10000011\",\"userName\":\"噠噠噠\"}","src":"Live_10000011"},{"dst":"Live_10000011","message_type":"group_message","ms":1637027064897,"payload":"{\"currencyType\":1,\"giftId\":\"\",\"giftName\":\"\",\"giftPrice\":\"\",\"gitType\":0,\"gitUrl\":\"\",\"headUrl\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg\",\"isOfficialStar\":0,\"message\":\"默默哦\",\"num\":0,\"state\":0,\"type\":1,\"userId\":\"10000011\",\"userName\":\"噠噠噠\"}","src":"Live_10000011"},{"dst":"Live_10000011","message_type":"group_message","ms":1637027069321,"payload":"{\"currencyType\":1,\"giftId\":\"\",\"giftName\":\"\",\"giftPrice\":\"\",\"gitType\":0,\"gitUrl\":\"\",\"headUrl\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg\",\"isOfficialStar\":0,\"message\":\"再仔细找找\",\"num\":0,\"state\":0,\"type\":1,\"userId\":\"10000011\",\"userName\":\"噠噠噠\"}","src":"Live_10000011"},{"dst":"Live_10000011","message_type":"group_message","ms":1637027473251,"payload":"{\"currencyType\":1,\"giftId\":\"\",\"giftName\":\"\",\"giftPrice\":\"\",\"gitType\":0,\"gitUrl\":\"\",\"headUrl\":\"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg\",\"isOfficialStar\":0,\"message\":\"用\",\"num\":0,\"state\":0,\"type\":1,\"userId\":\"10000011\",\"userName\":\"噠噠噠\"}","src":"Live_10000011"}]
	 * request_id : 233226_10036759354951183805
	 * result : success
	 */

	private String code;
	private String request_id;
	private String result;
	private List<Messages> messages;

	public boolean isSuccess() {
		return result.equals("success") && code.equals("ok");
	}

	@NoArgsConstructor
	@Data
	public static class Messages implements Serializable {
		/**
		 * dst : Live_10000011
		 * message_type : group_message
		 * ms : 1637027056776
		 * payload : {"currencyType":1,"giftId":"","giftName":"","giftPrice":"","gitType":0,"gitUrl":"","headUrl":"http://fubishi.oss-accelerate.aliyuncs.com/pgtalkcs/upload/20201107/1604731590853_00fdf198f327a69f43d5accd73146711.jpg","isOfficialStar":0,"message":"还好还好哈","num":0,"state":0,"type":1,"userId":"10000011","userName":"噠噠噠"}
		 * src : Live_10000011
		 */

		private String dst;
		private String message_type;
		private long ms;
		private String payload;
		private String src;
	}
}

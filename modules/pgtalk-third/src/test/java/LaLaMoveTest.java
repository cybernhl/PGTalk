import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import kong.unirest.HttpMethod;
import org.apache.commons.lang.StringEscapeUtils;
import org.junit.Test;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.enums.LaLaMoveOrderStatus;
import org.springblade.third.model.lalamove.vo.LaLaMoveNotifyVO;
import org.springblade.third.utils.ApiUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * @author Tyd
 * @date 2021/09/30 14:54
 */
public class LaLaMoveTest {

	@Test
	public void 解密() {

		String dateKey = "MOIGG9LJLWMKQVWY21IS4EQKFNG906O2";

		String sign = "VjfXPMFcTh07GoaPz3ptVtJEj/0bQS4TyhT2oWW0OrvLKaoybfCFmiSw1WWruujz2jt+miU6Wt5rmb4hUqh1r1vMo4nw/qdttyft0XIMxYxXZihOIbQQHfPUC8oZetgMdKv+j2v5Q01xn+mY2efiXkaWURf1+yG4nCx9OL0LHbzQs1XahO5hPB8n9pU16Ja9qvIL0SsyqXjDawFnYWs+WlE6K01CEpHyPDyTU4mA+seiiXEwd8lJhJqzMSbeuWtwaWKFqXNzGapA6XSR8MGcQ/JGdXytl7BD+dgq1+zYCto=";

		String decodeData = ApiUtils.decodeData(dateKey, sign, false);

		System.out.println(decodeData);

	}

	@Test
	public void 生成司機接單通知() {

		String apiKey = "pk_prod_4383fb2d8c0cca25d62b00ce247ac999";
		String secret = "REDACTED-SEE-ORIGINAL-ARCHIVE";

		LocalDateTime dateTime = LocalDateTime.of(2021, 10, 28, 10, 0, 0);

		String status = LaLaMoveOrderStatus.ON_GOING.name();
		String previousStatus = LaLaMoveOrderStatus.ASSIGNING_DRIVER.name();

		String timestamp = dateTime.atZone(ZoneId.systemDefault()).toInstant().getEpochSecond() + "";

		String date = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"));

		String content = "{\n" +
			"    \"apiKey\": \"pk_prod_4383fb2d8c0cca25d62b00ce247ac999\",\n" +
			"    \"timestamp\": 1635389923,\n" +
			"    \"signature\": \"1619233a7f6aafa8c47ed9e0f7bf006ca8a928ac5ebdd0e42276614ede5fadbb\",\n" +
			"    \"eventId\": \"B32BEC3B-2C43-A785-089F-A6BF6F5B7E08\",\n" +
			"    \"eventType\": \"ORDER_STATUS_CHANGED\",\n" +
			"    \"data\": {\"order\": {\n" +
			"        \"id\": \"124548202749\",\n" +
			"        \"city\": \"TW_TPE\",\n" +
			"        \"status\": \"ON_GOING\",\n" +
			"        \"driverId\": \"1063275\",\n" +
			"        \"shareLink\": \"https://share.lalamove.com/?TW100211028095634440810010032321039&lang=zh_TW&sign=cb6dffcce10e4c252161a9a914cdcc23&source=api_wrapper\",\n" +
			"        \"previousStatus\": \"ASSIGNING_DRIVER\",\n" +
			"        \"updatedAt\": \"2021-10-28T10:15.00Z\"\n" +
			"    }}\n" +
			"}";

		LaLaMoveNotifyVO laLaMoveNotifyVO = JSON.parseObject(content, LaLaMoveNotifyVO.class, Feature.OrderedField);

		com.alibaba.fastjson.JSONObject data = JSON.parseObject(StringEscapeUtils.unescapeHtml(laLaMoveNotifyVO.getData()));

		JSONObject order = data.getJSONObject("order");
		order.put("updatedAt", date);
		order.put("status", status);
		order.put("previousStatus", previousStatus);
		data.put("order", order);

		String body = data.toJSONString();

		String rawSignature = timestamp + "\r\n" + HttpMethod.POST.name() + "\r\n" + "/pgTalk-third/lalamove/notify" + "\r\n\r\n" + body;

		String encrypt = DigestUtil.hmacSha256Hex(rawSignature, secret).toLowerCase();

		laLaMoveNotifyVO.setSignature(encrypt);
		laLaMoveNotifyVO.setTimestamp(timestamp);
		laLaMoveNotifyVO.setData(data.toJSONString());

		System.out.println(Func.toJson(laLaMoveNotifyVO));

	}

	@Test
	public void 司機取貨消息通知() {

		String apiKey = "pk_prod_4383fb2d8c0cca25d62b00ce247ac999";
		String secret = "REDACTED-SEE-ORIGINAL-ARCHIVE";

		LocalDateTime dateTime = LocalDateTime.of(2021, 10, 28, 10, 15, 0);

		String timestamp = dateTime.atZone(ZoneId.systemDefault()).toInstant().getEpochSecond() + "";

		String date = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"));

		String status = LaLaMoveOrderStatus.PICKED_UP.name();
		String previousStatus = LaLaMoveOrderStatus.ON_GOING.name();

		String content = "{\n" +
			"    \"apiKey\": \"pk_prod_4383fb2d8c0cca25d62b00ce247ac999\",\n" +
			"    \"timestamp\": 1635389923,\n" +
			"    \"signature\": \"1619233a7f6aafa8c47ed9e0f7bf006ca8a928ac5ebdd0e42276614ede5fadbb\",\n" +
			"    \"eventId\": \"B32BEC3B-2C43-A785-089F-A6BF6F5B7E08\",\n" +
			"    \"eventType\": \"ORDER_STATUS_CHANGED\",\n" +
			"    \"data\": {\"order\": {\n" +
			"        \"id\": \"124548202749\",\n" +
			"        \"city\": \"TW_TPE\",\n" +
			"        \"status\": \"ON_GOING\",\n" +
			"        \"driverId\": \"1063275\",\n" +
			"        \"shareLink\": \"https://share.lalamove.com/?TW100211028095634440810010032321039&lang=zh_TW&sign=cb6dffcce10e4c252161a9a914cdcc23&source=api_wrapper\",\n" +
			"        \"previousStatus\": \"ASSIGNING_DRIVER\",\n" +
			"        \"updatedAt\": \"2021-10-28T10:15.00Z\"\n" +
			"    }}\n" +
			"}";

		LaLaMoveNotifyVO laLaMoveNotifyVO = JSON.parseObject(content, LaLaMoveNotifyVO.class, Feature.OrderedField);

		com.alibaba.fastjson.JSONObject data = JSON.parseObject(StringEscapeUtils.unescapeHtml(laLaMoveNotifyVO.getData()));

		JSONObject order = data.getJSONObject("order");
		order.put("updatedAt", date);
		order.put("status", status);
		order.put("previousStatus", previousStatus);
		data.put("order", order);

		String body = data.toJSONString();

		String rawSignature = timestamp + "\r\n" + HttpMethod.POST.name() + "\r\n" + "/pgTalk-third/lalamove/notify" + "\r\n\r\n" + body;

		String encrypt = DigestUtil.hmacSha256Hex(rawSignature, secret).toLowerCase();

		laLaMoveNotifyVO.setSignature(encrypt);
		laLaMoveNotifyVO.setTimestamp(timestamp);
		laLaMoveNotifyVO.setData(data.toJSONString());

		System.out.println(Func.toJson(laLaMoveNotifyVO));

	}

	@Test
	public void 外送訂單已完成() {

		String apiKey = "pk_prod_4383fb2d8c0cca25d62b00ce247ac999";
		String secret = "REDACTED-SEE-ORIGINAL-ARCHIVE";

		LocalDateTime dateTime = LocalDateTime.of(2021, 10, 28, 10, 42, 0);

		String timestamp = dateTime.atZone(ZoneId.systemDefault()).toInstant().getEpochSecond() + "";

		String date = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"));

		String status = LaLaMoveOrderStatus.COMPLETED.name();
		String previousStatus = LaLaMoveOrderStatus.PICKED_UP.name();

		String content = "{\n" +
			"    \"apiKey\": \"pk_prod_4383fb2d8c0cca25d62b00ce247ac999\",\n" +
			"    \"timestamp\": 1635389923,\n" +
			"    \"signature\": \"1619233a7f6aafa8c47ed9e0f7bf006ca8a928ac5ebdd0e42276614ede5fadbb\",\n" +
			"    \"eventId\": \"B32BEC3B-2C43-A785-089F-A6BF6F5B7E08\",\n" +
			"    \"eventType\": \"ORDER_STATUS_CHANGED\",\n" +
			"    \"data\": {\"order\": {\n" +
			"        \"id\": \"124548202749\",\n" +
			"        \"city\": \"TW_TPE\",\n" +
			"        \"status\": \"ON_GOING\",\n" +
			"        \"driverId\": \"1063275\",\n" +
			"        \"shareLink\": \"https://share.lalamove.com/?TW100211028095634440810010032321039&lang=zh_TW&sign=cb6dffcce10e4c252161a9a914cdcc23&source=api_wrapper\",\n" +
			"        \"previousStatus\": \"ASSIGNING_DRIVER\",\n" +
			"        \"updatedAt\": \"2021-10-28T10:15.00Z\"\n" +
			"    }}\n" +
			"}";

		LaLaMoveNotifyVO laLaMoveNotifyVO = JSON.parseObject(content, LaLaMoveNotifyVO.class, Feature.OrderedField);

		com.alibaba.fastjson.JSONObject data = JSON.parseObject(StringEscapeUtils.unescapeHtml(laLaMoveNotifyVO.getData()));

		JSONObject order = data.getJSONObject("order");
		order.put("updatedAt", date);
		order.put("status", status);
		order.put("previousStatus", previousStatus);
		data.put("order", order);

		String body = data.toJSONString();

		String rawSignature = timestamp + "\r\n" + HttpMethod.POST.name() + "\r\n" + "/pgTalk-third/lalamove/notify" + "\r\n\r\n" + body;

		String encrypt = DigestUtil.hmacSha256Hex(rawSignature, secret).toLowerCase();

		laLaMoveNotifyVO.setSignature(encrypt);
		laLaMoveNotifyVO.setTimestamp(timestamp);
		laLaMoveNotifyVO.setData(data.toJSONString());

		System.out.println(Func.toJson(laLaMoveNotifyVO));

	}
}

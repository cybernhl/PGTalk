import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import kong.unirest.json.JSONObject;
import org.junit.Test;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.ResponseSpec;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.dto.PiPayRequestDTO;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;

import java.util.List;
import java.util.Map;

/**
 * PiPay信用卡测试
 *
 * @author Tyd
 * @date 2021/08/02 16:46
 */
public class PiPayTest {

	public static final String URL = "https://sandbox-api.pchomepay.com.tw";

	public static final String APP_ID = "A5FFB4626137227352A5CCBC2148";

	public static final String SECRET_CODE = "REDACTED-SEE-ORIGINAL-ARCHIVE";


	@Test
	public void 获取Token() {

		String action = URL + "/v1/token";

		Unirest.config().verifySsl(false);
		JsonNode jsonNode = HttpRequest.post(action)
			.baseAuth(APP_ID, "1111111111")
			.disableSslValidation()
			.execute()
			.onFailed((request, e) -> {
				System.out.println(e.getMessage());
			})
			.onSuccessful(ResponseSpec::asJsonNode);

		if (Func.isNotEmpty(jsonNode)) {
			System.out.println(jsonNode.toPrettyString());
		}


	}

	/*
	{
	  "token" : "37Uax0qYhqr93zLjgqQYWm6o3u5d6GzgJr7NmEsS",
	  "expired_in" : 28800,
	  "expired_timestamp" : 1631188322
	}
	 */

	@Test
	public void 下单() {

		String action = URL + "/v1/payment";

		List<String> payTypes = Lists.newArrayList();
		payTypes.add("CARD");

		List<PiPayRequestDTO.Items> items = Lists.newArrayList();
		items.add(new PiPayRequestDTO.Items().setName("测试").setUrl("http://fubishi.oss-accelerate.aliyuncs.com/pgtalk/upload/20200508/1588943844020_01bd25a355db297d9e149ec659190a42.jpg"));

		PiPayRequestDTO piPayRequestDTO = new PiPayRequestDTO();
		piPayRequestDTO.setOrder_id("5");
		piPayRequestDTO.setAmount(1);
		piPayRequestDTO.setPay_type(payTypes);
		piPayRequestDTO.setItems(items);
		piPayRequestDTO.setNotify_url("http://2848-113-110-133-4.ngrok.io/pgTalk-finance/creditCardCallback/PiPay/callback");
		piPayRequestDTO.setReturn_url("http://2848-113-110-133-4.ngrok.io/pgTalk-finance/creditCardCallback/PiPay/callback");
		piPayRequestDTO.setFail_return_url("http://2848-113-110-133-4.ngrok.io/pgTalk-finance/creditCardCallback/PiPay/callback");

		String body = new Gson().toJson(piPayRequestDTO);
		System.out.println(body);

		/*JsonNode jsonNode = HttpRequest.post(action)
			.baseAuth(APP_ID, SECRET_CODE)
			.addHeader("pcpay-token", "37Uax0qYhqr93zLjgqQYWm6o3u5d6GzgJr7NmEsS")
			.disableSslValidation()
			.bodyJson(piPayRequestDTO)
			.execute()
			.asJsonNode();

		System.out.println(jsonNode.toPrettyString());*/

		Unirest.config().verifySsl(false);

		HttpResponse<kong.unirest.JsonNode> response = Unirest.post(action)
			.basicAuth(APP_ID, SECRET_CODE)
			.header("pcpay-token", "37Uax0qYhqr93zLjgqQYWm6o3u5d6GzgJr7NmEsS")
			.body(piPayRequestDTO)
			.asJson();
		JSONObject jsonObject = response.getBody().getObject();
		if (response.isSuccess()) {
			System.out.println(jsonObject.getString("payment_url"));
		} else {
			System.out.println(jsonObject.getString("message"));
		}

	}

	@Test
	public void analyze() {

		String content = "{\"notify_type\":\"order_confirm\",\"notify_message\":\"{\\\"order_id\\\":\\\"5\\\",\\\"amount\\\":\\\"1\\\",\\\"pay_type\\\":\\\"CARD\\\",\\\"trade_amount\\\":1,\\\"platform_amount\\\":0,\\\"pp_fee\\\":1,\\\"create_date\\\":\\\"20210909160727\\\",\\\"pay_date\\\":\\\"20210909160809\\\",\\\"actual_pay_date\\\":\\\"20210909160809\\\",\\\"fail_date\\\":null,\\\"status\\\":\\\"S\\\",\\\"status_code\\\":null,\\\"payment_info\\\":{\\\"installment\\\":\\\"1\\\",\\\"rate\\\":0.02,\\\"pp_rate\\\":null,\\\"card_last_number\\\":\\\"0527\\\",\\\"pp_fee\\\":1},\\\"available_date\\\":\\\"20210915000000\\\",\\\"items\\\":[{\\\"name\\\":\\\"测试\\\",\\\"url\\\":\\\"http:\\\\/\\\\/fubishi.oss-accelerate.aliyuncs.com\\\\/pgtalk\\\\/upload\\\\/20200508\\\\/1588943844020_01bd25a355db297d9e149ec659190a42.jpg\\\"}]}\"}";

		com.alibaba.fastjson.JSONObject jsonObject = JSON.parseObject(content);
		System.out.println(jsonObject.getJSONObject("notify_message"));


	}

	@Test
	public void 訂單查詢() {
		Map<String, String> hashMap = Maps.newHashMap();
		hashMap.put("pcpay-token", "_DfGVYnyuP5ZxIWBo6z3LobQEJBVgkp7L7c1wj2q");
		Unirest.config().verifySsl(false);
		String orderNo = "1437679044109074433";
		String action = URL + "/v1/payment/{orderNo}";
		HttpResponse<PiPayOrderInfoVO> response = Unirest.get(action)
			.basicAuth(APP_ID, SECRET_CODE)
			.headers(hashMap)
			.routeParam("orderNo", orderNo)
			.asObject(PiPayOrderInfoVO.class);
		System.out.println(Func.toJson(response.getBody()));
	}


}

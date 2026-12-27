import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.joda.time.DateTime;
import org.springblade.core.tool.utils.Func;
import org.springblade.third.model.dto.*;
import org.springblade.third.utils.ApiAesUtils;
import org.springblade.third.utils.ApiUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// 发起无感支付
public class ThirdTestDemo {

	/**
	 * 第三方應用的平台ID,平台生成
	 */
	private static String APP_ID = "P3MJI80VU3DZLRC3MB";//需要替换正式的APP_ID
	/**
	 * 系統級加密秘鑰，平台生成，可以动态调整
	 */
	private static String SECRET_KEY = "REDACTED-SEE-ORIGINAL-ARCHIVE";//需要替换正式的SECRET_KEY
	/**
	 * 數據體加密秘鑰,平台生成
	 */
	private static String DATA_KEY = "2SGFTHGX2AVEEI8ZJMJQDB9PPA6WZE5F";//需要替换正式的DATA_KEY

	/**
	 * 数据体加密,以用户注册为例
	 */
	public static Map<String, String> encodeData() {
		//数据体
		Map<String, String> map = new HashMap<String, String>();
		map.put("account", "test");
		map.put("passWord", "6DnNiAC7uFLfIUtcx0mkfgbv5YWdM7VivZyEYBbJBia9c9hkgD6dDv6yGQOuCcOs");
		map.put("companyCode", "511");
		map.put("uId", "VXGSjAiEqGWliErNB5VAYNYX");
		map.put("phone", "13800138000");
		System.err.println(ApiUtils.toJson(map));
		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);
		return params;
	}

	public static Map<String, String> 发送授权码() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("App_Id", "22");
		//加密
		String inputData = ApiUtils.encodeData("22", ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData("22", "22", params);
		System.err.println(data);

		return params;
	}

	public static Map<String, String> 获取授权(String code) {

		Map<String, String> map = new HashMap<String, String>();
		map.put("Secret_Key", "22");
		map.put("au_code", code);
		map.put("grant_type", "authorization_code");
		//加密
		String inputData = ApiUtils.encodeData("22", ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData("22", "22", params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 充值测试() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("transaction_Id", IdWorker.getTimeId());
		map.put("uid", "1158563418557992961");
		map.put("currency", "HKT");
		map.put("amount", "1");
		map.put("realAmount", "1");
		map.put("exchangeRate", "1");
		map.put("fee", "0");
		map.put("country", "86");
		map.put("phone", "13715189151");
		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 支付测试() {

		PgPayOrderDTO dto = new PgPayOrderDTO();
		dto.setMchId(APP_ID);
		dto.setDescription("测试商品");
		dto.setOutTradeNo(UUID.randomUUID().toString());
		dto.setExpireTime("2022-10-14 11:00:00");
		dto.setAttach("");
		dto.setNotifyUrl("11");
		dto.setAmount(new BigDecimal("10"));
		dto.setPayFee(new BigDecimal("0"));
		dto.setTotal(new BigDecimal("10"));
		dto.setPaymentCode("1580748422266896385");
		dto.setTradeType("APP");

		System.out.println(JSONObject.toJSONString(dto));
		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, JSONObject.toJSONString(dto), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}


	public static Map<String, String> 退款测试() {

		PgPayRefundDTO dto = new PgPayRefundDTO();
		dto.setMchId(APP_ID);
		dto.setOutRefundNo(UUID.randomUUID().toString());
		dto.setTransactionId("202201111046366631480732849441804290");
		dto.setOutTradeNo("21159");
		dto.setNotifyUrl("http://192.168.2.55:8080/pgtalk/index/callback");
		dto.setRefundDesc("退款");
		dto.setRefundFee(new BigDecimal("14"));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, JSONObject.toJSONString(dto));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 保存抽奖记录测试() {

		List<Map> prizes = Lists.newArrayList();
		Map<String, String> stringMap = Maps.newHashMap();
		stringMap.put("prize", "1");
		stringMap.put("amount", "4");

		Map<String, String> stringMap1 = Maps.newHashMap();
		stringMap1.put("prize", "13");
		stringMap1.put("amount", "1");

		Map<String, String> stringMap2 = Maps.newHashMap();
		stringMap2.put("prize", "14");
		stringMap2.put("amount", "5.1");

		prizes.add(stringMap1);
		prizes.add(stringMap);
		prizes.add(stringMap2);

		Map<String, Object> map = new HashMap<String, Object>();
		map.put("userId", "21912");
		map.put("prizes", prizes);

		System.out.println(Func.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, Func.toJson(map), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 抽奖支出测试() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("userId", "10000011");
		map.put("transactionId", UUID.randomUUID().toString());
		map.put("money", "1");
		map.put("remark", "测试");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 获取用户id测试() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("token", "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI5MDAwMDAwMiIsImlhdCI6MTYyNTE5NTQyMCwiZXhwIjoxNjI2NDA1MDIwfQ.DbQI88p_r4j4c-1qaHlyx9u5ro7v0umnH7DafP8-R6zCmtW7FCL_5lVixlfluh5RZumIYrorweKPxYZ3tHRGWg");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 授权测试() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("authCode", "test");
		map.put("appId", APP_ID);
		map.put("secretKey", SECRET_KEY);

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 授权测试v1() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("userName", "+88613715189151");
		map.put("appId", APP_ID);
		map.put("password", "123123");
		map.put("grantType", "password");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> token有效期测试() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("appId", APP_ID);
		map.put("uid", "10000011");
		map.put("access_token", "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI5MDAwMDAwMiIsImlhdCI6MTYyNTE5NTQyMCwiZXhwIjoxNjI2NDA1MDIwfQ.DbQI88p_r4j4c-1qaHlyx9u5ro7v0umnH7DafP8-R6zCmtW7FCL_5lVixlfluh5RZumIYrorweKPxYZ3tHRGWg");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 获取用户信息() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("appId", APP_ID);
		map.put("userId", "10000011");
		map.put("accessToken", "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkxMiIsImlhdCI6MTY0MDc3MjUwNSwiZXhwIjoxNjQxOTgyMTA1fQ.IDtDJwA1Svh4EzT6lC0TSLHEVczkCO_pPx4fSsAZ3riVutciVR5e_BpqJXtuVpaU3EIh71qVLnfAuNOpOqSrTw");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 刷新token() {

		Map<String, String> map = new HashMap<String, String>();
		map.put("appId", APP_ID);
		map.put("userId", "21912");
		map.put("refreshToken", "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkxMiIsImlhdCI6MTU5OTgxMDU1MywiZXhwIjoxNjAwNDE1MzUzfQ.07ya1TIlMIRu5K4FAly2i0EPYITAy_t64X32WqMrJisviQPZX4RJJCTWsS2jZSfKsHvEbiOcfGyNCNH_PpbR3A");

		System.out.println(ApiUtils.toJson(map));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, ApiUtils.toJson(map));
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 游戏充值() {

		ThirdGameRechargeDTO thirdGameRechargeDTO = new ThirdGameRechargeDTO();
		thirdGameRechargeDTO.setUserId(22385L);
		thirdGameRechargeDTO.setMoney(new BigDecimal("100"));
		thirdGameRechargeDTO.setAmount(new BigDecimal("10"));
		thirdGameRechargeDTO.setRealAmount(new BigDecimal("10"));
		thirdGameRechargeDTO.setTransactionId("test");
		thirdGameRechargeDTO.setRemark("测试");
		thirdGameRechargeDTO.setMchId(APP_ID);
		thirdGameRechargeDTO.setHandlingFee(new BigDecimal("0"));

		System.out.println(Func.toJson(thirdGameRechargeDTO));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, Func.toJson(thirdGameRechargeDTO), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 第三方交易() {

		ThirdTransactionDTO thirdGameRechargeDTO = new ThirdTransactionDTO();
		thirdGameRechargeDTO.setUserId(22385L);
		thirdGameRechargeDTO.setAmount(new BigDecimal("-900"));
		thirdGameRechargeDTO.setTransactionId("test");
		thirdGameRechargeDTO.setMchId(APP_ID);
		thirdGameRechargeDTO.setTradeType(-1);
		thirdGameRechargeDTO.setAccessToken("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkxMiIsImlhdCI6MTYxNzk1MzI4MCwiZXhwIjoxNjE5MTYyODgwfQ.XosVtxma0OAeuOzU6AZotr293Ul7wdcGnwcmInUNSmn5S2v-usj4JunNQDxBeLDU19W141X7fSbS0qDehzp1xQ");
		thirdGameRechargeDTO.setDescription("測試");

		System.out.println(Func.toJson(thirdGameRechargeDTO));

		//加密
		String inputData = ApiUtils.encodeData(DATA_KEY, Func.toJson(thirdGameRechargeDTO), true);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	/**
	 * 数据体解密,以用户注册为例
	 */
	public static void decodeData(){
		try {
			Map<String, String> params = encodeData();
			if(null != params && params.containsKey("Input_Data")){
				String inputData = params.get("Input_Data");
				//解密
				String mapJson = ApiAesUtils.decrypt(inputData, ApiAesUtils.restoreSecretKey(DATA_KEY.getBytes()));
				System.out.println(mapJson);
				//转为map
				Map<String, String> map = ApiUtils.toMap(mapJson);
				System.out.println(map);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * 数据体签名,以用户注册为例
	 */
	public static void generateData(){
		Map<String, String> params = encodeData();
		//生成签名
		ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(params);
	}

	/**
	 * 校验签名,以用户注册为例
	 */
	public static void checkSignature(){
		Map<String, String> params = encodeData();
		//生成签名
		ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		if(null != params && params.containsKey("signature")){
			//保留旧的 签名
			String signature = params.get("signature");
			//去掉key为 signature 的健值对
			params.remove("signature");
			//再次签名
			String actualSign = ApiUtils.createSignature(SECRET_KEY, params);
			Long dt = new DateTime().getMillis() / 1000;
			//比较签名与app_id、时间戳
			if(signature.equals(actualSign) && APP_ID.equals(params.get("App_Id")) && dt <=Long.valueOf(params.get("timestamp"))){
				System.err.println("校验通过");
			}else{
				System.err.println("校验失败");
			}
		}
	}

	public static Map<String, String> 加密測試() {

		String inputData = "GZFVbQNtEPhtGW817QJNf+V8IiXEL7QStg8txyZjSpdne9ZigGTaP+ae5e+QOSSoawF4aVH+DL7ZMF7Cwi6etjK8sWz6xS+D6YgU7k6ggykbJRCORySOG0W5d5Ua5qSSZePAr+LlUKpZCcd/2viCU0QuBGitZXrY2IHRZcuQ5elXcOMJy/Hl/Sq63FRS62yfIjedDMMH/WKXXV+OBzzAw6y1ZCMBjN3K2ViQC4NOTDARtULqwm5OUidRQ3M0piVOPkHQ8dTGLcyYpBfDdFwVex5AXgBJLYAWjKXGo7Fyz80Ll997Kldi98/d5mksRo5/iWVTItUWrc94yH0bXWVB2KieJngt1/hMuAL+mSNEaZR0EE04D6Hyk40XPCFmMUtE4rcsv+l8YAmtSSxosYgVz4WkffsdgHb3NDs1E5BCH5lIBdLDJkkRWX4HxXt90vH+";

		//加密
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	public static Map<String, String> 獲取商品(String code) {

		Map<String, String> map = new HashMap<String, String>();
		map.put("page", "1");
		map.put("limit", "10");
		map.put("cat_id", code);
		//加密
		String inputData = Aes256Util.encrypt(ApiUtils.toJson(map), DATA_KEY);
		Map<String, String> params = new HashMap<String, String>();
		params.put("Input_Data", inputData);
		System.out.println(params);

		//生成签名
		Map<String, String> data = ApiUtils.generateData(APP_ID, SECRET_KEY, params);
		System.err.println(data);
		return params;
	}

	/**
	 * 调整签名顺序
	 *
	 * @author Tyd
	 * @date 2019/5/15 15:45
	 */
	public static Map<String, String> adjustSignatureOrder(CommonRequestDTO commonRequestDTO) {
		Map<String, String> params = Maps.newTreeMap();
		params.put("App_Id", commonRequestDTO.getApp_Id());
		params.put("Input_Data", commonRequestDTO.getInput_Data());
		params.put("nonce", commonRequestDTO.getNonce());
		params.put("timestamp", commonRequestDTO.getTimestamp());
		params.put("signature", commonRequestDTO.getSignature());
		return params;
	}

	/**
	 * main 测试入口
	 * @param args
	 */
	public static void main(String[] args) {
		//测试数据体加密
		//encodeData();
		//测试数据体解密
		//decodeData();
		//测试签名
		//generateData();
		//测试签名校验
//		checkSignature();

//		System.out.println(JSONObject.toJSONString(发送授权码()));

		/*String sign = "E45pb5d+OP07QYzCMJIxO7S6WT3DKm3AxSca/QAwscLbWkVTGeZsTFKhOTqWJkdbF/kNwMHfggP01UVN6lib6w==";

		String decodeData = ApiUtils.decodeData("22", sign);

		JSONObject jsonObject = JSONObject.parseObject(decodeData);

		String auCode = jsonObject.getString("au_code");*/

		System.out.println(JSONObject.toJSONString(支付测试()));
//		System.out.println(JSONObject.toJSONString(退款测试()));
//		System.out.println(JSONObject.toJSONString(获取用户id测试()));
//		System.out.println(JSONObject.toJSONString(保存抽奖记录测试()));
//		System.out.println(JSONObject.toJSONString(抽奖支出测试()));
//		System.out.println(JSONObject.toJSONString(授权测试()));
//		System.out.println(JSONObject.toJSONString(授权测试v1()));
//		System.out.println(JSONObject.toJSONString(token有效期测试()));
//		System.out.println(JSONObject.toJSONString(获取用户信息()));
//		System.out.println(JSONObject.toJSONString(刷新token()));
//		System.out.println(JSONObject.toJSONString(加密測試()));
//		System.out.println(JSONObject.toJSONString(游戏充值()));
//		System.out.println(JSONObject.toJSONString(第三方交易()));
//		System.out.println(JSONObject.toJSONString(獲取商品("2734")));

		/*String decodeData = ApiUtils.decodeData(DATA_KEY, "BMzUnR/CqI9A75mAfiIorw==");

		System.out.println(decodeData);*/

		//{access_token=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkxMiIsImlhdCI6MTU5OTgxMDU1MywiZXhwIjoxNTk5ODk2OTUzfQ.WNePAUALvWRmHATFojQ2IshP_bIcryUCoTSAVftPPhYUhKe37ZXA_1DI1c6_0mDMf6vMPzsGWe3sRFT7U_Py1w, refresh_token=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIyMTkxMiIsImlhdCI6MTU5OTgxMDU1MywiZXhwIjoxNjAwNDE1MzUzfQ.07ya1TIlMIRu5K4FAly2i0EPYITAy_t64X32WqMrJisviQPZX4RJJCTWsS2jZSfKsHvEbiOcfGyNCNH_PpbR3A, user_id=21912, expires_in=86400, app_id=48215B568526C9B5BC}

		/*String sign = "3CccPXSaNlbobGoxZqTLkN9EKYZelpeRdKvr4+rEvlWXoRlKO5TYiSnPoYTl8vif2ceGE2LvHkeGjQlA+YLQ+WsVZSm5wBiZqQFkhhxkQQjiHA/rFa78G8vnwlc5KQmqwjWtLqQ7taP2Qv1AXJJfYjTja333ZJRq/DIYWaAZR9ZfLAt0DLMIwgR5QTLu22+z0Xj/o9CchCctsLlmCs+Y5jyxFRqqojE8ZM1yugpkN/k16cD+Ufu4OZPm7ZDXZAnDsbxRZiUj8N4zKUZKHhjsw257d+Hy5F3+aXHf8SS8BW/pMoV5wZs6XaJormN5nuRwBZleFuyuMnIli8TPIBm+2soI1ZWP/sBi75N7ol018rANNiXVAI0DxZfq2Qou+rmHgsrewDogW459WcXFeTJ4g2x8Fv7+Hy5VVo5hfQC3yKKtZ/C+k8BlQR4V7djl7I5pOIYjFOzSOMQvIsAMS1tU7l/JMLBHsUaTCYKsq/szQZhTOSXC96tbnZjKb64gz70wmmwW/wpFb1SoVuzdrq7CBL8pA+1TsqBuSzzsoqYsy5SiftZ4oPGLfFFRG7O6JsW5WRiUsVO6YyntTFVFAlqWsNxS9jzMjdfQPOj2dA3TSsyXL6zZUCxtfYon9Lq9Tdns";

		String decodeData = ApiUtils.decodeData(DATA_KEY, sign);

		System.out.println(decodeData);*/

/*		String content = "1309375361328660482";

		String encodeData = ApiUtils.encodeData(DATA_KEY, content);

		System.out.println(encodeData);

		String decodeData = ApiUtils.decodeData(DATA_KEY, encodeData);

		System.out.println(decodeData);*/


		/*String sign = "OMmUYmRsQ8ZDFW/tzWl2V+HeFO7LQ6iwFunPbwXtX/uR1BB2qdzBuwI1PMurSdTkt9y2GERhNoFt0a3S0oQ4uhxnpoubt82uRsFk2IdtZoRVxM6pDPZUBirUKgmMPgZHE5/sPU0QjLotylI4lhEPRAZJmYE/65leXU3x03eOF//NgxSJHxV74mOhqVEI/gxTrvevW6zbTeWSH1O4A9d9qTe88G61eou01Im39czdHoOuIxJO52IdL3m2JdT+0yo5OP5u3YPEj71LlAq9xPXoa3i9aEDMFHviRjQGNyo976FeUoKKYgBYeLWkkdOmFRp0p/ea/3P49jgUFAhF3WC+0x2FaBLacV6uuBZXq7Fu2jg=";

		System.out.println(sign.length());

		String decodeData = ApiUtils.decodeData(DATA_KEY, sign, true);

		System.out.println(decodeData);

		String content = "{\"signature\":\"6QnM2xt1CVj6PmL5ClUgus3gc/yDpeoV2bieV/wcTT4=\",\"app_Id\":\"Z5PPN4PHWS0BWTAZZQ\",\"nonce\":\"7971363236\",\"input_Data\":\"Fb+Ubv59iOBzVEIsXxH5lU5pEpfQLKoYsb5lyaASDdBeY9Qm82YRB8pOcJgOLaCVv5Xh9HXbgc9norixS9GStddKZ/84UqG8Yi82LVAS4Q1xUFPNlhB5cqpBnRx06qT3ZyasInuJZG6FWcwa4X81Nifl7LmFc7LtLohq95QJTDoS9rkKOcZabmEZEbP5Bfu+DJtKtZCwfPLGG94aOWIynLC/4mdY/C2tiThMSNjueWTCLbC/B2ejfAXr7qJBZJlU9JeUFgVrTm5rFWh4KzlPG1DZtCYZRLGE3YFhkdqTzBFfsrJAc+Kln6NDwyvkLycb58pi2q0BDzejcx8esp8e+w==\",\"timestamp\":\"1621323056\"}";

		CommonRequestDTO commonRequestDTO = JSONObject.parseObject(content, CommonRequestDTO.class);

		// 调整签名顺序
		Map<String, String> stringMap = adjustSignatureOrder(commonRequestDTO);

		// 验证签名
		boolean checkSignature = ApiUtils.checkSignature("7RFMYECBFNPWVBK1ZZRC5ICDJPE3FZU8", stringMap);

		System.out.println(checkSignature);*/


	}
}

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.dxc.epos.api.ApiClient;
import org.junit.Test;
import org.springblade.creditcard.model.SinopacOrderVO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 信用卡测试
 *
 * @author Tyd
 * @date 2021/08/02 16:46
 */
public class CreditCardTest {


	@Test
	public void 授權() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid("37");
		apiClient.setTransCode("00");
		apiClient.setExpireDate("2210");
		apiClient.setPan("4058650600065507");
		apiClient.setMemberId("");
		apiClient.setCvv2("395");
		apiClient.setTransMode("0");
		apiClient.setTransAmt("10");
		apiClient.setCustomerIp("127.0.0.1");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setFrontendUrl("http://192.168.2.55/pgTalk-finance/creditCardCallback/sinopac/callback");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.post();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 取消授权() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid("1430798031736410114");
		apiClient.setTransCode("01");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.post();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 退货() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid("1437400900131139585");
		apiClient.setTransCode("03");
		apiClient.setTransAmt("90");
		apiClient.setApproveCode("005024");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.post();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 取消退货() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid("1435149397237874690");
		apiClient.setTransCode("06");
		apiClient.setApproveCode("ST5500");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.post();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 查詢() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setOid("34");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.query();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				SinopacOrderVO sinopacOrderVO = new SinopacOrderVO()
					.setApproveCode(apiClient.getApproveCode())
					.setResponseCode(apiClient.getResponseCode())
					.setResponseMsg(apiClient.getResponseMsg())
					.setTransTime(apiClient.getTransTime())
					.setTransDate(apiClient.getTransDate())
					.setTransCode(apiClient.getTransCode())
					.setExecute(apiClient.getExecute())
					.setTransAmt(apiClient.getTransAmt())
					.setOid(apiClient.getOid())
					.setPan(apiClient.getPan());
				System.out.println(JSON.toJSONString(sinopacOrderVO));
				System.out.println(sinopacOrderVO.isSettlementProcessSuccess());
				System.out.println(sinopacOrderVO.isSuccess());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 請款() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid("36");
		apiClient.setTransAmt("1");
		apiClient.setTransCode("02");
		apiClient.setApproveCode("005005");
		apiClient.setCustomerIp("127.0.0.1");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.post();
			System.out.println(rtnCode);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 銀聯卡() {
		int rtnCode = 0;
		ApiClient apiClient = new ApiClient();

		String orderId = IdWorker.getIdStr();

		apiClient.clear();
		apiClient.setMid("8075427166080K1");
		apiClient.setTid("80015743");
		apiClient.setOid(orderId);
		apiClient.setTransCode("00");
		apiClient.setExpireDate("2210");
		apiClient.setPan("4058650600065507");
		apiClient.setMemberId("");
		apiClient.setCvv2("395");
		apiClient.setTransMode("0");
		apiClient.setTransAmt("1");
		apiClient.setCustomerIp("127.0.0.1");
		apiClient.setDoname("eposuat.sinopac.com");
		apiClient.setSecurityId("e34d4464c6d34e8fa767552fbf898c60");
		apiClient.setFrontendUrl("https://99a1b7b1a0c0.ngrok.io/pgTalk-finance/creditCardCallback/sinopac/callback");
		apiClient.setDebug(true);
		try {
			rtnCode = apiClient.postCup();
			System.out.println(rtnCode);
			System.out.println("訂單號==" + orderId);
			if (rtnCode == 2) {
				System.out.println("授權回應碼==" + apiClient.getResponseCode());
				System.out.println("授權回應訊息==" + apiClient.getResponseMsg());
				System.out.println("授權碼==" + apiClient.getApproveCode());
				System.out.println("交易代碼==" + apiClient.getTransCode());
				System.out.println("交易日期==" + apiClient.getTransDate());
				System.out.println("交易時間==" + apiClient.getTransTime());
				System.out.println("執行日期==" + apiClient.getRequestDate());
				System.out.println("執行金額==" + apiClient.getRequestAmt());
				System.out.println("執行狀態==" + apiClient.getExecute());
				System.out.println("3D 認證結果==" + apiClient.getSecureStatus());
			}

			if (rtnCode == 1) {
				System.out.println(apiClient.getHtml());
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	@Test
	public void 網頁版() {

		String mid = "8075427166080K1";
		String tid = "80015743";
		String oid = "6";
		String transMode = "0";
		String transAmt = "1";
		String frontendUrl = "https://99a1b7b1a0c0.ngrok.io/pgTalk-finance/creditCardCallback/sinopac/callback";

		String url="https://eposuat.sinopac.com//HPPRequest"+
			"?mid="+mid+
			"&tid="+tid+
			"&oid="+oid+
			"&transMode="+transMode+
			"&transAmt="+transAmt+
			"&frontendUrl="+ frontendUrl;

		System.out.println(url);

	}

	@Test
	public void test() {
		List<String> orderNos = Collections.synchronizedList(new ArrayList<String>());
		IntStream.range(0,8000).parallel().forEach(i->{
			String s = "RT" + IdWorker.getIdStr().substring(2);
			System.out.println(s);
			orderNos.add(s);
		});

		List<String> filterOrderNos = orderNos.stream().distinct().collect(Collectors.toList());

		System.out.println("生成订单数："+orderNos.size());
		System.out.println("过滤重复后订单数："+filterOrderNos.size());
		System.out.println("重复订单数："+(orderNos.size()-filterOrderNos.size()));
	}

}

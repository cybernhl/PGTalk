import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.springblade.common.utils.ElectronInvoiceUtil;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.vo.ElectronInvoiceResVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.InvoiceReqUrlEnum;

import java.time.Instant;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/12/22 17:52
 */
public class ElectronInvoiceTest {


	@Test
	public void 發票作廢測試() {

		String invoiceUrl =  "https://einvoice-stage.ecpay.com.tw/B2CInvoice";
		String merchantId =  "2000132";
		String revision =  "3.2.8";
		String key =  "ejCk326UnaZWKisg";
		String iv =  "q9jcZX8Ib9LM8wYk";
		Long timestamp = Instant.now().getEpochSecond();
		String invoiceNo = "MJ80010655";
		Long invoiceDateLong = 1627537647000L;
		String invoiceDate = DateUtils.timeStamp2Date(Func.toStr(invoiceDateLong / 1000), "yyyy/MM/dd");
		String reason = "测试";

		//開始作廢
		String invoiceVoidUrl = invoiceUrl + InvoiceReqUrlEnum.作廢發票.getCode();
		//得到請求 加密 實體
		String invalidReqEncryptData = ElectronInvoiceUtil.getInvalidReqEncryptData(merchantId, invoiceNo, invoiceDate, reason, key,iv);
		//得到請求json
		String invalidEncryptData = ElectronInvoiceUtil.getReqEncryptData(merchantId,timestamp,revision,invalidReqEncryptData);
		String invalidVoidResult = HttpUtil.postJson(invoiceVoidUrl,invalidEncryptData);

		ElectronInvoiceResVO electronInvoiceResVO = JSONObject.parseObject(invalidVoidResult,ElectronInvoiceResVO.class);

		String data = electronInvoiceResVO.getData();

		Map invalidResMap = ElectronInvoiceUtil.decrypt(data, key, iv);

		System.out.println(Func.toJson(invalidResMap));
	}
}

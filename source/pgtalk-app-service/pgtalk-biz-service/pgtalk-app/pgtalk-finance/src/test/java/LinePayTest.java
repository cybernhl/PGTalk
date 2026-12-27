import com.google.common.collect.Lists;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.HmacUtils;
import org.junit.Test;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.model.dto.LinePaymentRequestDTO;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * @author Tyd
 * @date 2021/07/09 10:40
 */
public class LinePayTest {


	public static String encrypt(final String keys, final String data) {
		return toBase64String(HmacUtils.getHmacSha256(keys.getBytes()).doFinal(data.getBytes()));
	}

	public static String toBase64String(byte[] bytes) {
		byte[] byteArray = Base64.encodeBase64(bytes);
		return new String(byteArray);
	}

	@Test
	public void test() {

		LinePaymentRequestDTO form = new LinePaymentRequestDTO();
		form.setAmount(new BigDecimal(1000));
		form.setCurrency("TWD");
		UUID order_uuid = UUID.randomUUID();
		form.setOrderId(order_uuid.toString());

		int package_id = 1;
		LinePaymentRequestDTO.Packages productPackageForm = new LinePaymentRequestDTO.Packages();
		productPackageForm.setId(Integer.toString(package_id));
		productPackageForm.setAmount(new BigDecimal("1000"));


		LinePaymentRequestDTO.Packages.Products productForm = new LinePaymentRequestDTO.Packages.Products();
		productForm.setId("PGSTORE_FOOD_1");
		productForm.setName("芒果");
		productForm.setImageUrl("https://images.pexels.com/photos/1132348/pexels-photo-1132348.jpeg");
		productForm.setQuantity(new BigDecimal("10"));
		productForm.setPrice(new BigDecimal("30"));
		productPackageForm.setProducts(Lists.newArrayList(productForm));
		form.setPackages(Lists.newArrayList(productPackageForm));

		LinePaymentRequestDTO.RedirectUrls redirectUrls = new LinePaymentRequestDTO.RedirectUrls();
		redirectUrls.setConfirmUrl("http://127.0.0.1:9000/linepay_confirm");
		redirectUrls.setCancelUrl("http://127.0.0.1:9000/linepay_cancel");
		form.setRedirectUrls(redirectUrls);

//		StringBuilder stringBuilder = new StringBuilder();
//		stringBuilder.append("amount=" + amount);
//		stringBuilder.append("&currency=TWD");
//		stringBuilder.append("&orderId=merchant_order_id");
//		stringBuilder.append("&packages=" + Func.toJson(Lists.newArrayList(productPackageForm)));
//		stringBuilder.append("&redirectUrls=" + Func.toJson(redirectUrls));
//
//		System.out.println(stringBuilder);

		String ChannelSecret = "REDACTED-SEE-ORIGINAL-ARCHIVE";
		String requestUri = "/v3/payments/request";
		String nonce = UUID.randomUUID().toString();
		String json = Func.toJson(form);
		String data = ChannelSecret + requestUri + json + nonce;
		System.out.println("RequestUri:" + requestUri);
		System.out.println("Nonce:" + nonce);
		System.out.println("RequestBody:" + json);
		System.out.println("SignatureData:" + data);
		String signature = encrypt(ChannelSecret, data);
		System.out.println("Signature:" + signature);
	}


}

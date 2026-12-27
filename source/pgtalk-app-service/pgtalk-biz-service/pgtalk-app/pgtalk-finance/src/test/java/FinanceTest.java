import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.test.BladeSpringRunner;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.FinanceApplication;
import org.springblade.finance.model.dto.LinePaymentRequestDTO;
import org.springblade.finance.service.ConsumerDiscountActivityService;
import org.springblade.finance.service.LinePayApiService;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/07/14 15:51
 */
@RunWith(BladeSpringRunner.class)
@SpringBootTest(classes = FinanceApplication.class)
@BladeBootTest(appName = LauncherConstant.APPLICATION_IM_FINANCE_NAME, profile = "dev", enableLoader = true)
public class FinanceTest {

	@Autowired
	private LinePayApiService linePayApiService;

	@Autowired
	private ConsumerDiscountActivityService consumerDiscountActivityService;

	@Test
	public void testLinePayDetail() {
		String transactionId = "2021071500679573710";
		System.out.println(linePayApiService.checkPaymentStatus(transactionId));
	}

	@Test
	public void testLinePayConfirm() {
		String transactionId = "2021071500679683510";
		BigDecimal money = MoneyFormatUtils.moneyFormatToBigDecimal(new BigDecimal("10.00"), 0);
		System.out.println(linePayApiService.confirmOrders(transactionId, "TWD", money));
	}

	@Test
	public void testLinePay() {

		LinePaymentRequestDTO form = new LinePaymentRequestDTO();
		form.setAmount(new BigDecimal("10.00"));
		form.setCurrency("TWD");
		String order_uuid = IdWorker.get32UUID();
		form.setOrderId(order_uuid);

		int package_id = 1;
		LinePaymentRequestDTO.Packages productPackageForm = new LinePaymentRequestDTO.Packages();
		productPackageForm.setId(Integer.toString(package_id));
		productPackageForm.setAmount(new BigDecimal("10.00"));

		LinePaymentRequestDTO.Packages.Products productForm = new LinePaymentRequestDTO.Packages.Products();
		productForm.setId("PGSTORE_FOOD_1");
		productForm.setName("芒果");
		productForm.setImageUrl("https://images.pexels.com/photos/1132348/pexels-photo-1132348.jpeg");
		productForm.setQuantity(BigDecimal.ONE);
		productForm.setPrice(new BigDecimal("10.00"));
		productPackageForm.setProducts(Lists.newArrayList(productForm));

		form.setPackages(Lists.newArrayList(productPackageForm));

		LinePaymentRequestDTO.RedirectUrls redirectUrls = new LinePaymentRequestDTO.RedirectUrls();
		redirectUrls.setConfirmUrl("http://127.0.0.1:9000/linepay_confirm");
		redirectUrls.setCancelUrl("http://127.0.0.1:9000/linepay_cancel");
		redirectUrls.setConfirmUrlType("CLIENT");
		redirectUrls.setCancelUrl("test");
		form.setRedirectUrls(redirectUrls);

		System.out.println(Func.toJson(form));

		System.out.println(linePayApiService.generateOrders(form));
	}

	@Test
	public void 计算优惠() {
		Long userId = 21910L;
		Long merchantId = 22385L;
		BigDecimal amount = new BigDecimal("100");
		boolean isRecommend = true;
		System.out.println(consumerDiscountActivityService.getDiscountBearMoney(userId, merchantId, amount, isRecommend));
	}
}

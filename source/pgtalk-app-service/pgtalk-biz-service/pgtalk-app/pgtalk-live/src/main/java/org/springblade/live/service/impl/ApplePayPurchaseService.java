package org.springblade.live.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.AppPurchaseRechargeRecord;
import org.springblade.live.model.dto.ApplePayDTO;
import org.springblade.live.service.IAppPurchaseRechargeRecordService;
import org.springblade.live.service.PurchaseService;
import org.springblade.live.utils.IosVerifyUtil;
import org.springframework.stereotype.Service;

/**
 * 苹果支付
 *
 * @author Tyd
 * @date 2020/6/9 10:20
 */
@Log4j2
@Service
@AllArgsConstructor
public class ApplePayPurchaseService implements PurchaseService {

    private IAppPurchaseRechargeRecordService appPurchaseRechargeRecordService;

	/**
	 * 苹果内购校验
	 *
	 * @param applePay
	 * @return
	 */
	@RedisLock(value = "ApplePayLock:", param = "#applePay.platformOrderId")
	public Result applePayCallBack(ApplePayDTO applePay) {
		log.info("苹果内购校验开始》》》");
		log.info("用户ID》》》" + applePay.getUserId());
		log.info("交易ID》》》" + applePay.getTransactionId());
		log.info("平台交易ID》》》" + applePay.getPlatformOrderId());
		log.info(" base64校验体》》》" + applePay.getPayload());
		AppPurchaseRechargeRecord rechargeRecord = appPurchaseRechargeRecordService.getById(applePay.getPlatformOrderId());
		if (Func.isEmpty(rechargeRecord)) {
			return Result.createFail("订单不存在");
		} else if (Func.isNotEmpty(rechargeRecord) && rechargeRecord.getStatus() == 1) {
			return Result.createFail("订单已处理");
		}
		String verifyResult = null;
		String payload = applePay.getPayload().replaceAll("%2B", "+");
		try {
			verifyResult = IosVerifyUtil.buyAppVerify(payload, 1);
		} catch (Exception e1) {
			return Result.createFail("请求苹果认证失败");
		}
		if (Func.isBlank(verifyResult)) {
			return Result.createFail("苹果内购无数据返回");
		} else {
			log.info("苹果平台返回JSON》》》" + verifyResult);
			JSONObject appleReturn = JSONObject.parseObject(verifyResult);
			String states = appleReturn.getString("status");
			log.info("states》》》" + states);
			log.info("appleReturn》》》" + appleReturn);
			//是沙盒环境，应沙盒测试，否则执行下面
			if ("21007".equals(states)) {
				try {
					verifyResult = IosVerifyUtil.buyAppVerify(payload, 0);//2.再沙盒测试  发送平台验证
				} catch (Exception e) {
					return Result.createFail("请求苹果认证失败");
				}
				appleReturn = JSONObject.parseObject(verifyResult);
				states = appleReturn.getString("status");
			}
			//验证状态码
			if ("0".equals(states)) {
				String receipt = appleReturn.getString("receipt");
				JSONObject returnJson = JSONObject.parseObject(receipt);
				String inApp = returnJson.getString("in_app");
				JSONArray arr = JSONArray.parseArray(inApp);
				boolean flag= false;
				//如果单号一致  则保存到数据库
				if (arr.size() > 0) {
					try {
						for (int i = 0;i<arr.size();i++){
							JSONObject obj = (JSONObject) arr.get(i);
							// 交易中有当前交易，则认为交易成功
							if (applePay.getTransactionId().equals(obj.get("transaction_id"))) {
								flag = true;
							}
							//处理业务逻辑
							if (flag) {
								String productId = obj.getString("product_id");
								if (!productId.equalsIgnoreCase(rechargeRecord.getProductId())) {
									return Result.createFail("商品不一致");
								} else {
									// 处理充值
									appPurchaseRechargeRecordService.handlingRecharge(applePay, productId);
								}
							}
						}
					} catch (Exception e) {
						return Result.createFail(TipConstant.RECHARGE_ERROR);
					}
				}
			}
		}
		return Result.createFail(TipConstant.RECHARGE_ERROR);
    }
}

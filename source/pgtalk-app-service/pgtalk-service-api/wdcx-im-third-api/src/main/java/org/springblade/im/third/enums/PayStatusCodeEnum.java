package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.api.IResultCode;

/**
 * 支付状态订单
 *
 * @author Tyd
 * @date 2020-08-21 15:01
 */
@Getter
@AllArgsConstructor
public enum PayStatusCodeEnum implements IResultCode {

    SUCCESS(0, "SUCCESS"),
    OUT_TRADE_NO_USED(2001, "商戶訂單號重複"),
    ORDER_NOT_EXIST(2002, "訂單不存在"),
    ORDER_CLOSED(2003, "訂單已關閉"),
    ORDER_EXPIRED(2004, "訂單已過期"),
    NOT_ENOUGH(2005, "餘額不足"),
    MCH_NOT_EXISTS(2006, "商戶號不存在"),
    PARAM_ERROR(2007, "參數錯誤"),
    ORDER_NOT_READY(2008, "訂單處理中，暫時無法退款，請稍後再試"),
    INVALID_REFUND(2009, "無效退款"),
    OUT_REFUND_NO_USED(2009, "商戶退款訂單號重複"),
    REFUND_FEE_MISMATCH(2010, "訂單金額或退款金額與之前請求不一致，請核實後再試"),
    MERCHANT_CONFIG_MISMATCH(2011, "商家存在未配置的參數，請聯繫商家解決"),
    MERCHANT_PARAM_ERROR(2012, "商家參數格式錯誤，請聯繫商家解決"),
	ORDER_PAY_FAIL(2013, "訂單支付失敗"),
	ORDER_PAY_TIME_OUT(2014, "訂單支付超時"),
	USER_PAYING(2015, "用戶支付中,需要輸入密碼"),
	BUYER_MISMATCH(2016, "支付賬號錯誤"),
	SYSTEMERROR(2017, "系統超時"),
	AUTH_CODE_ERROR(2018, "授權碼參數錯誤"),
	NO_OPEN_RECHARGE(2019, "未開啟儲值"),
	USER_RECHARGE_LIMIT(2020, "用戶儲值到達上限"),
    ;


    private int code;

    private String message;

}

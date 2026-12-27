package org.springblade.finance.virtualaccount;

/**
 * @author Tyd
 * @date 2020/07/29 16:41
 */
public interface PayConfig {

    /**
     * 企业识别码
     */
    String ENTERPRISE_IDENTIFICATION_CODE = "344";

    /**
     * 账号检验码
     */
    String ACCOUNT_CHECK_CODE = "3713713713713";

    String CACHE_KEY = "order:key:";

    String ORDER_CACHE_KEY = "BankAccountOrder:";

    /**
     * 金额校验码
     */
    String MONEY_CHECK_CODE = "87654321";

    /**
     * 台新账号检验码
     */
    String TX_ACCOUNT_CHECK_CODE = "313131313131313";

    /**
     * 金额校验码
     */
    String TX_MONEY_CHECK_CODE = "5432341";

    /**
     * 中信金额校验码
     */
    String ZX_MONEY_CHECK_CODE = "3713713713";

    /**
     * 被动通知地址
     */
    String QUERY_URL = "http://kgiexpresst.kgibank.com/KgiWs2/services/DataWs";



    int EXPIRED_DAY = 1;

    int EXPIRED_LENGTH = 4;

    /**
     * 回调间隔
     */
    int[] INTERVAL = {15, 15, 30, 180, 600, 1200, 1800, 1800, 1800, 3600};

    /**
     * 未支付
     */
    String NOT_PAY = "NOT_PAY";

    /**
     * 支付成功
     */
    String SUCCESS = "SUCCESS";

    /**
     * 支付失败
     */
    String PAY_ERROR = "PAY_ERROR";

    /**
     * 订单已关闭
     */
    String CLOSED = "CLOSED";

    /**
     * 退款异常
     */
    String CHANGE = "CHANGE";

    /**
     * 待回调
     */
    int CALLBACK_WAIT = 0;

    /**
     * 回调成功
     */
    int CALLBACK_SUCCESS = 1;

    /**
     * 回调失败
     */
    int CALLBACK_ERROR = 2;


    /**
     * 交易类型
     */
    String WEB = "WEB";

    /**
     * 交易类型
     */
    String QRCODE = "QRCODE";

    /**
     * 交易类型
     */
    String APP = "APP";

    /**
     * 二维码地址
     */
    String QRCODE_URL = "pgtalk://pgpay/bizpayurl?mch_id=APPID&prepayid=PREPAYID";

}

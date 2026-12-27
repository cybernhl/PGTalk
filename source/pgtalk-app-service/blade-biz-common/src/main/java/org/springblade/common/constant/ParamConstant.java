/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.common.constant;

/**
 * 参数常量
 *
 * @author Chill
 */
public interface ParamConstant {

	/**
	 * 默认头像
	 */
	String DEFAULT_AVATAR = "DefaultAvatar";

	/**
	 * 返现比例
	 */
	String CASHBACK_SCALE = "CashBackScale";

	/**
	 * 任務調度地址
	 */
	String JOB_TASK_URL = "JobTaskUrl";

	/**
	 * 凯基银行 密码
	 */
	String KJ_BANK_PASSWORD = "kjBankPassword";

	/**
	 * 凯基银行 傳送端公司統編
	 */
	String KJ_BANK_SENDERID = "kjBankSenderID";

	/**
	 * 凯基银行 委托单位代码
	 */
	String KJ_BANK_INQOPTNO = "kjBankINQOPTNO";

	/**
	 * 凯基银行 委托单位代码
	 */
	String KJ_BANK_ACNO = "kjBankACNO";

	/**
	 * 凯基银行 请求地址
	 */
	String KJ_BANK_ENDPOINT = "kjBankEndpoint";

	/**
	 * 是否隐藏功能
	 */
	String IS_ENABLE_HIDE_FUNCTION = "IsEnableHideFunction";

	/**
	 * 结账限制
	 */
	String WITHDRAW_LIMIT = "WithdrawLimit";

	/**
	 * 资金操作限制ip地址
	 */
	String MONEY_OPERATE_IP_ADDRESS = "MoneyOperateIpAddress";

	/**
	 * 墨攻账号
	 */
	String MOHIST_BARCODE = "MohistBarcode";
	/**
	 * 電子發票url
	 */
	String INVOICE_URL = "InvoiceUrl";

	/**
	 * 電子發票特店編號
	 */
	String INVOICE_MERCHANT_ID = "InvoiceMerchantId";

	/**
	 * 電子發票版本號
	 */
	String INVOICE_REVISION = "InvoiceRevision";

	/**
	 * 電子發票key
	 */
	String INVOICE_KEY = "InvoiceKey";

	/**
	 * 電子發票iv
	 */
	String INVOICE_IV = "InvoiceIv";

	/**
	 * 声聊手续费
	 */
	String VOICE_CHAT_PLATFORM_COMMISSION = "voiceChatPlatformCommission";

	/**
	 * 是否显示剩餘可結算收益
	 */
	String SHOW_LIVE_INCOME_DETAIL_WITH_PGP = "ShowLiveIncomeDetailWithPgp";

	/**
	 * PT抵扣活動全域開關
	 */
	String IS_ENABLE_PT_ACTIVITY = "IsEnablePTActivity";

	/**
	 * PT比例全局設定
	 */
	String PT_PROPORTION_RATIO = "ptProportionRatio";

	/**
	 * 店家負擔佔比
	 */
	String BUSINESS_PROPORTION_RATIO = "businessProportionRatio";

	/**
	 * 是否啟用直播首頁Link
	 */
	String ENABLE_LIVE_INDEX_LINK = "enableLiveIndexLink";

	/**
	 * 開啓個人口令紅包
	 */
	String IS_ENABLE_SELF_PWD_RED_PACKET = "isEnableSelfPwdRedPacket";

	/**
	 * 開啓群組口令紅包
	 */
	String IS_ENABLE_GROUPS_PWD_RED_PACKET = "isEnableGroupsPwdRedPacket ";

	/**
	 * 不參加PT活動的商家
	 */
	String NO_PARTICIPATE_PT_PROPORTION_MERCHANT = "noParticipatePtProportionMerchant";
}

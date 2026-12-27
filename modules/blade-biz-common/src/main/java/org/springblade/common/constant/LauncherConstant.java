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

import org.springblade.core.launch.constant.AppConstant;

import static org.springblade.core.launch.constant.AppConstant.APPLICATION_NAME_PREFIX;

/**
 * 通用常量
 *
 * @author Chill
 */
public interface LauncherConstant {

	/**
	 * nacos namespace id
	 */
	String NACOS_NAMESPACE = "f447a694-519a-4255-95f9-bcbb5a5d6369";

	/**
	 * nacos local 地址
	 */
	String NACOS_LOCAL_ADDR = "127.0.0.1:8848";

	/**
	 * nacos dev 地址
	 */
	String NACOS_DEV_ADDR = "192.168.2.22:8848";

	/**
	 * nacos prod 地址
	 */
	String NACOS_PROD_ADDR = "10.140.0.38:8848";

	/**
	 * nacos test 地址
	 */
	String NACOS_TEST_ADDR = "pgtalk-nacos.pgtalk:8848";

	/**
	 * nacos sim 地址
	 */
	String NACOS_SIM_ADDR = "10.140.0.9:8848";

	/**
	 * sentinel dev 地址
	 */
	String SENTINEL_DEV_ADDR = "127.0.0.1:8858";

	/**
	 * sentinel prod 地址
	 */
	String SENTINEL_PROD_ADDR = "10.140.0.38:8858";

	/**
	 * sentinel test 地址
	 */
	String SENTINEL_TEST_ADDR = "172.21.64.216:8858";

	/**
	 * sentinel sim 地址
	 */
	String SENTINEL_SIM_ADDR = "10.140.0.9:8858";

	/**
	 * zipkin dev 地址
	 */
	String ZIPKIN_DEV_ADDR = "http://127.0.0.1:9411";

	/**
	 * zipkin prod 地址
	 */
	String ZIPKIN_PROD_ADDR = "http://10.140.0.38:9411";

	/**
	 * zipkin test 地址
	 */
	String ZIPKIN_TEST_ADDR = "http://172.21.64.216:9411";

	/**
	 * zipkin sim 地址
	 */
	String ZIPKIN_SIM_ADDR = "http://10.140.0.9:9411";

	/**
	 * seata dev 地址
	 */
	String SEATA_DEV_ADDR = "192.168.2.22:8091,192.168.2.55:8091";

	/**
	 * seata prod 地址
	 */
	String SEATA_PROD_ADDR = "10.140.0.38:8091,10.140.0.38:8092";

	/**
	 * seata test 地址
	 */
	String SEATA_TEST_ADDR = "pgtalk-seata.pgtalk:8091";

	/**
	 * seata sim 地址
	 */
	String SEATA_SIM_ADDR = "10.140.0.9:8091";
	/**
	 * dbuuo提供者
	 */
	String APPLICATION_DUBBO_PROVIDER_NAME = APPLICATION_NAME_PREFIX + "dubbo-provider";

	/**
	 * dbuuo消费者
	 */
	String APPLICATION_DUBBO_CONSUMER_NAME = APPLICATION_NAME_PREFIX + "dubbo-consumer";

	/**
	 * seata订单
	 */
	String APPLICATION_SEATA_ORDER_NAME = APPLICATION_NAME_PREFIX + "seata-order";

	/**
	 * seata库存
	 */
	String APPLICATION_SEATA_STORAGE_NAME = APPLICATION_NAME_PREFIX + "seata-storage";

	/**
	 * easypoi
	 */
	String APPLICATION_EASYPOI_NAME = APPLICATION_NAME_PREFIX + "easypoi";

	/**
	 * kafka
	 */
	String APPLICATION_KAFKA_NAME = APPLICATION_NAME_PREFIX + "kafka";

	/**
	 * rabbit
	 */
	String APPLICATION_RABBIT_NAME = APPLICATION_NAME_PREFIX + "rabbit";

	/**
	 * stream消费者
	 */
	String APPLICATION_STREAM_CONSUMER_NAME = APPLICATION_NAME_PREFIX + "stream-consumer";

	/**
	 * stream生产者
	 */
	String APPLICATION_STREAM_PROVIDER_NAME = APPLICATION_NAME_PREFIX + "stream-provider";

	/**
	 * im admin
	 */
	String APPLICATION_IM_ADMIN_NAME = "pgTalk-admin";

	/**
	 * im service
	 */
	String APPLICATION_IM_APP_NAME = "pgTalk-app";

	/**
	 * im push
	 */
	String APPLICATION_IM_PUSH_NAME = "pgTalk-push";

	/**
	 * im connect
	 */
	String APPLICATION_IM_CONNECT_NAME = "pgTalk-connect";

	/**
	 * im dispatcher
	 */
	String APPLICATION_IM_DISPATCHER_NAME = "pgTalk-dispatcher";

	String APPLICATION_IM_DISPATCHER_GROUP_NAME = "pgTalk-dispatcher-group";

	String APPLICATION_IM_DISPATCHER_P2P_NAME = "pgTalk-dispatcher-p2p";

	String APPLICATION_IM_DISPATCHER_SYS_NAME = "pgTalk-dispatcher-sys";

	String APPLICATION_IM_DISPATCHER_VOICE_NAME = "pgTalk-dispatcher-voice";

	/**
	 * im store
	 */
	String APPLICATION_IM_STORE_NAME = "pgTalk-store";

	/**
	 * operation
	 */
	String APPLICATION_IM_OPERATION_NAME = "pgTalk-operation";

	/**
	 * 用户
	 */
	String APPLICATION_IM_USER_NAME = "pgTalk-user";

	/**
	 * 用户认证
	 */
	String APPLICATION_IM_USER_AUTH_NAME = "pgTalk-user-auth";

	/**
	 * 好友
	 */
	String APPLICATION_IM_FRIEND_NAME = "pgTalk-friend";

	/**
	 * 朋友圈
	 */
	String APPLICATION_IM_FEED_NAME = "pgTalk-feed";

	/**
	 * 群组
	 */
	String APPLICATION_IM_GROUP_NAME = "pgTalk-group";

	/**
	 * 资金
	 */
	String APPLICATION_IM_FINANCE_NAME = "pgTalk-finance";

	/**
	 * 直播
	 */
	String APPLICATION_IM_LIVE_NAME = "pgTalk-live";

	/**
	 * 活动
	 */
	String APPLICATION_IM_ACTIVITY_NAME = "pgTalk-activity";

	/**
	 * 第三方服务
	 */
	String APPLICATION_IM_THIRD_NAME = "pgTalk-third";

	/**
	 * 信用卡
	 */
	String APPLICATION_IM_CREDIT_CARD_NAME = "pgTalk-creditCard";

	/**
	 * 影片
	 */
	String APPLICATION_IM_MOVIE_NAME = "pgTalk-movie";

	/**
	 * 優惠券
	 */
	String APPLICATION_IM_COUPON_NAME = "pgTalk-coupon";

	/**
	 * seata file模式
	 */
	String FILE_MODE = "file";

	/**
	 * seata nacos模式
	 */
	String NACOS_MODE = "nacos";

	/**
	 * seata default模式
	 */
	String DEFAULT_MODE = "default";

	/**
	 * seata group后缀
	 */
	String GROUP_NAME = "-group";

	/**
	 * seata 命名空间
	 */
	String SEATA_NAMESPACE_DEV = "fc0dc81d-6bf4-4991-b14a-ced21a054a44";

	String SEATA_NAMESPACE_PROD = "da8d1007-d055-4980-ac0d-f28df5ae93aa";

	/**
	 * seata配置分组
	 */
	String SEATA_GROUP = "SEATA_GROUP";

	/**
	 * seata 服务组格式
	 *
	 * @param appName 服务名
	 * @return group
	 */
	static String seataServiceGroup(String appName) {
		return appName.concat(GROUP_NAME);
	}

	/**
	 * 动态获取nacos地址
	 *
	 * @param profile 环境变量
	 * @return addr
	 */
	static String nacosAddr(String profile) {
		switch (profile) {
			case (AppConstant.PROD_CODE):
				return NACOS_PROD_ADDR;
			case (AppConstant.TEST_CODE):
				return NACOS_TEST_ADDR;
			case (AppConstant.SIM_CODE):
				return NACOS_SIM_ADDR;
			case (AppConstant.DEV_CODE):
				return NACOS_DEV_ADDR;
			default:
				return NACOS_LOCAL_ADDR;
		}
	}

	/**
	 * 动态获取sentinel地址
	 *
	 * @param profile 环境变量
	 * @return addr
	 */
	static String sentinelAddr(String profile) {
		switch (profile) {
			case (AppConstant.PROD_CODE):
				return SENTINEL_PROD_ADDR;
			case (AppConstant.SIM_CODE):
				return SENTINEL_SIM_ADDR;
			case (AppConstant.TEST_CODE):
				return SENTINEL_TEST_ADDR;
			default:
				return SENTINEL_DEV_ADDR;
		}
	}

	/**
	 * 动态获取zipkin地址
	 *
	 * @param profile 环境变量
	 * @return addr
	 */
	static String zipkinAddr(String profile) {
		switch (profile) {
			case (AppConstant.PROD_CODE):
				return ZIPKIN_PROD_ADDR;
			case (AppConstant.SIM_CODE):
				return ZIPKIN_SIM_ADDR;
			case (AppConstant.TEST_CODE):
				return ZIPKIN_TEST_ADDR;
			default:
				return ZIPKIN_DEV_ADDR;
		}
	}

	/**
	 * 动态获取seata地址
	 *
	 * @param profile 环境变量
	 * @return addr
	 */
	static String seataAddr(String profile) {
		switch (profile) {
			case (AppConstant.PROD_CODE):
				return SEATA_PROD_ADDR;
			case (AppConstant.SIM_CODE):
				return SEATA_SIM_ADDR;
			case (AppConstant.TEST_CODE):
				return SEATA_TEST_ADDR;
			default:
				return SEATA_DEV_ADDR;
		}
	}

	static String seataNamespace (String profile) {
		switch (profile) {
			case (AppConstant.DEV_CODE):
				return SEATA_NAMESPACE_DEV;
			default:
				return SEATA_NAMESPACE_PROD;
		}
	}

}

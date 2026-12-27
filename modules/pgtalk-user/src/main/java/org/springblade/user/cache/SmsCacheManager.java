package org.springblade.user.cache;

import com.alibaba.excel.util.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/12/07 19:31
 */
@Component
public class SmsCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String SMS_IP_ADDRESS_LIMIT = "SmsIpAddressLimit";
	public static final String IP_ADDRESS_SEND_SMS_COUNT = "IpAddressSendSmsCount:";

	public String getMobileKey(String nationalCode, String mobile, int type) {
		return getMobileKey(nationalCode + mobile, type);
	}

	public String getValidateResultMobileKey(String nationalCode, String mobile, int type) {
		return getValidateResultMobileKey(nationalCode + mobile, type);
	}

	public String getMobileKey(String codeMobile,int type){
		StringJoiner joiner = new StringJoiner(":");
		joiner.add(RedisConstant.SMS_KEY);
		joiner.add(codeMobile);
		joiner.add(Func.toStr(type));
		return joiner.toString();
	}

	public String getValidateResultMobileKey(String codeMobile,int type){
		StringJoiner joiner = new StringJoiner(":");
		joiner.add(RedisConstant.VALIDATERESULT_SMS_KEY);
		joiner.add(codeMobile);
		joiner.add(Func.toStr(type));
		return joiner.toString();
	}

	public void setValidateResultEffectiveTime(String nationalCode, String mobile, int type, String validateNum, long expireDate) {
		String mobileKey = getValidateResultMobileKey(nationalCode, mobile, type);
		bladeStringRedis.setEx(mobileKey, validateNum, TimeUnit.MINUTES.toSeconds(expireDate));
	}

	public String getValidateResultEffectiveData(String key) {
		return bladeStringRedis.get(key);
	}

    public void addValidCode(String nationalCode, String mobile, int type, String validateNum, long expireDate) {
        String mobileKey = getMobileKey(nationalCode, mobile, type);
        bladeStringRedis.setEx(mobileKey, validateNum, TimeUnit.MINUTES.toSeconds(expireDate));
    }

    public String getValidCode(String key) {
        return bladeStringRedis.get(key);
    }

    public int getLimitCount(String mobile) {
        String smsKey = RedisConstant.SMS_KEY + DateUtils.format(new Date(), "yyyyMMdd");
        String num = bladeStringRedis.hGet(smsKey, mobile);
        if (StringUtils.isBlank(num)) {
            return 0;
        }
        return Integer.parseInt(num);
    }

    public void addLimitCount(String mobile, int num) {
        String smsKey = RedisConstant.SMS_KEY + DateUtils.format(new Date(), "yyyyMMdd");
        if (num == 0) {
            bladeStringRedis.expire(smsKey, 60 * 60 * 24);
        }
        bladeStringRedis.hSet(smsKey, mobile, String.valueOf(num + 1));
    }

    public boolean isCheckSlider(String nationalCode, String mobile) {
        String mobileKey = RedisConstant.getSmsCheckSliderKey(nationalCode, mobile);
        String result = bladeStringRedis.get(mobileKey);
        return StringUtils.isNotBlank(result);
    }

    public void addCheckSlider(String nationalCode, String mobile) {
        String mobileKey = RedisConstant.getSmsCheckSliderKey(nationalCode, mobile);
        bladeStringRedis.setEx(mobileKey, "true", TimeUnit.MINUTES.toSeconds(10));
    }

	public String getSmsIpAddressLimit() {
		return bladeStringRedis.get(SMS_IP_ADDRESS_LIMIT);
	}

	public void setSmsIpAddressLimit(String ipAddress) {
		String ipList = bladeStringRedis.get(ipAddress);
		if (Func.isBlank(ipList)) {
			ipList = ipAddress + ";";
		} else {
			ipList = ipList.concat(ipAddress + ";");
		}
		bladeStringRedis.set(SMS_IP_ADDRESS_LIMIT, ipList);
	}

	public Integer getIpAddressSendSmsCount(String ipAddress) {
		String key = IP_ADDRESS_SEND_SMS_COUNT + ipAddress;
		return Func.toInt(bladeStringRedis.get(key), 0);
	}

	public Long setIpAddressSendSmsCount(String ipAddress, Duration time) {
		String key = IP_ADDRESS_SEND_SMS_COUNT + ipAddress;
		Long incr = bladeStringRedis.incr(key);
		bladeStringRedis.expire(key, time.getSeconds());
		return incr;
	}
}

package org.springblade.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.profile.DefaultProfile;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.user.config.oss.AliYunOssConfig;
import org.springblade.user.config.oss.AliYunStsOssConfig;
import org.springblade.user.config.oss.GoogleCloudStorageConfig;
import org.springblade.user.model.vo.OssStsTokenVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 阿里云直传授权
 *
 * @author Tyd
 * @date 2020/11/06 16:35
 */
@Slf4j
@Service
public class OssAuthTokenService {

    @Autowired
    private AliYunOssConfig ossConfig;

	@Autowired
	private GoogleCloudStorageConfig googleCloudStorageConfig;

	@Autowired
	private AliYunStsOssConfig aliYunStsOssConfig;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    /**
     * 获取阿里云直传凭证
     *
     * @author Tyd
     * @date 2020-11-06 16:44
     */
    public Result getOssStsToken() {
        Map<String, Object> map = Maps.newHashMap();
        String aliOssTokenKey = RedisConstant.ALI_OSS_TOKEN_KEY;
        String result = bladeStringRedis.get(aliOssTokenKey);
        if (StringUtils.isNotBlank(result)) {
            OssStsTokenVO ossStsTokenVO = JSON.parseObject(result, OssStsTokenVO.class);
            map.put("credentials", ossStsTokenVO);
            return Result.createSuccessData(map);
        }
        DefaultProfile profile = DefaultProfile.getProfile("ap-southeast-1", aliYunStsOssConfig.getAccessKeyID(), aliYunStsOssConfig.getAccessKeySecret());
        IAcsClient client = new DefaultAcsClient(profile);
        AssumeRoleRequest request = new AssumeRoleRequest();
        request.setRoleArn(aliYunStsOssConfig.getRoleArn());
        request.setRoleSessionName(aliYunStsOssConfig.getRoleSessionName());
        request.setDurationSeconds(aliYunStsOssConfig.getTokenExpireTime());
        try {
            AssumeRoleResponse response = client.getAcsResponse(request);
            AssumeRoleResponse.Credentials credentials = response.getCredentials();
            if (Objects.isNull(credentials)) {
                return Result.createFail(TipConstant.UN_AUTHORIZED);
            }
            OssStsTokenVO ossStsTokenVO = new OssStsTokenVO();
            BeanUtils.copyProperties(credentials, ossStsTokenVO);
            ossStsTokenVO.setBucketName(ossConfig.getBucketName());
            ossStsTokenVO.setEndpoint(ossConfig.getEndPoint());
            ossStsTokenVO.setObjectKey(ossConfig.getPrefix().concat("/upload"));
            ossStsTokenVO.setDomain(ossConfig.getCdnUrl());
            map.put("credentials", ossStsTokenVO);
			bladeStringRedis.setEx(aliOssTokenKey, JSON.toJSONString(ossStsTokenVO), TimeUnit.MINUTES.toSeconds(50));
            return Result.createSuccessData(map);
        } catch (ServerException e) {
            log.error("请求阿里云应用直传凭证失败:" + e.getErrMsg(), e);
        } catch (ClientException e) {
            log.error("请求阿里云应用直传凭证失败:" + e.getErrMsg(), e);
        }
        return Result.createFail(TipConstant.UN_AUTHORIZED);
    }

	/**
	 * 获取谷歌上传配置
	 * @return
	 */
	public Result getGoogleCloudStorageConfig() {
		Map<String, Object> map = Maps.newHashMap();
		map.put("storageBucket", googleCloudStorageConfig.getStorageBucket());
		map.put("domain", googleCloudStorageConfig.getCdnUrl());
		map.put("apiKey", googleCloudStorageConfig.getApiKey());
		map.put("authDomain", googleCloudStorageConfig.getAuthDomain());
		map.put("databaseURL", googleCloudStorageConfig.getDatabaseURL());
		return Result.createSuccessData(map);
    }

}

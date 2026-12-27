package org.springblade.im.service.impl;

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
import org.springblade.core.http.HttpRequest;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.config.AliYunOssConfig;
import org.springblade.im.config.AliYunStsOssConfig;
import org.springblade.im.config.CloudFlareStreamConfig;
import org.springblade.im.config.GoogleCloudStorageConfig;
import org.springblade.im.model.dto.CloudFlareUploadStreamDTO;
import org.springblade.im.model.vo.CloudFlareUploadStreamResultVO;
import org.springblade.im.model.vo.OssStsTokenVO;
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
	private AliYunStsOssConfig aliYunStsOssConfig;

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private GoogleCloudStorageConfig googleCloudStorageConfig;

	@Autowired
	private CloudFlareStreamConfig cloudFlareStreamConfig;

    /**
     * 获取阿里云直传凭证
     *
     * @author Tyd
     * @date 2020-11-06 16:44
     */
    public R<Map<String, Object>> getOssStsToken() {
        Map<String, Object> map = Maps.newHashMap();
        String aliOssTokenKey = RedisConstant.PGTALK_ALI_OSS_TOKEN_KEY;
        String result = bladeStringRedis.get(aliOssTokenKey);
        if (StringUtils.isNotBlank(result)) {
            OssStsTokenVO ossStsTokenVO = JSON.parseObject(result, OssStsTokenVO.class);
            map.put("credentials", ossStsTokenVO);
            return R.data(map);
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
                return R.fail(TipConstant.UN_AUTHORIZED);
            }
            OssStsTokenVO ossStsTokenVO = new OssStsTokenVO();
            BeanUtils.copyProperties(credentials, ossStsTokenVO);
            ossStsTokenVO.setBucketName(ossConfig.getMovieBucketName());
            ossStsTokenVO.setEndpoint(ossConfig.getEndPoint());
            ossStsTokenVO.setObjectKey(ossConfig.getPrefix().concat("/upload"));
            ossStsTokenVO.setDomain(ossConfig.getDomain());
            map.put("credentials", ossStsTokenVO);
			bladeStringRedis.setEx(aliOssTokenKey, JSON.toJSONString(ossStsTokenVO), TimeUnit.MINUTES.toSeconds(50));
            return R.data(map);
        } catch (ServerException e) {
            log.error("请求阿里云应用直传凭证失败:" + e.getErrMsg(), e);
        } catch (ClientException e) {
            log.error("请求阿里云应用直传凭证失败:" + e.getErrMsg(), e);
        }
        return R.fail(TipConstant.UN_AUTHORIZED);
    }

	/**
	 * 获取谷歌上传配置
	 * @return
	 */
	public R<Map<String, Object>> getGoogleCloudStorageConfig() {
		Map<String, Object> map = Maps.newHashMap();
		map.put("storageBucket", googleCloudStorageConfig.getStorageBucket());
		map.put("domain", googleCloudStorageConfig.getDomain());
		map.put("apiKey", googleCloudStorageConfig.getApiKey());
		map.put("authDomain", googleCloudStorageConfig.getAuthDomain());
		map.put("databaseURL", googleCloudStorageConfig.getDatabaseURL());
		return R.data(map);
	}

	public CloudFlareUploadStreamResultVO uploadStream(CloudFlareUploadStreamDTO dto) {
		String requestUrl = cloudFlareStreamConfig.getRequestUrl() + "/" + cloudFlareStreamConfig.getAccountId() + "/stream/copy";
		requestUrl = PlaceholderUtil.getDefaultResolver().resolve(requestUrl, cloudFlareStreamConfig.getAccountId());
		return HttpRequest.post(requestUrl)
			.bodyString(Func.toJson(dto))
			.addHeader("X-Auth-Key", cloudFlareStreamConfig.getAuthKey())
			.addHeader("X-Auth-Email", cloudFlareStreamConfig.getEmail())
			.execute().asValue(CloudFlareUploadStreamResultVO.class);
	}
}

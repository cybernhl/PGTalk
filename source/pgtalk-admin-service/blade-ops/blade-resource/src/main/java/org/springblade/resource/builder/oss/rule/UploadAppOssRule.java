package org.springblade.resource.builder.oss.rule;

import lombok.AllArgsConstructor;
import org.springblade.core.oss.rule.OssRule;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.StringPool;

/**
 * app
 *
 * @author Tyd
 * @date 2021/05/24 16:58
 */
@AllArgsConstructor
public class UploadAppOssRule implements OssRule {

	/**
	 * 租户模式
	 */
	private final Boolean tenantMode;

	@Override
	public String bucketName(String bucketName) {
		String prefix = (tenantMode) ? AuthUtil.getTenantId().concat(StringPool.DASH) : StringPool.EMPTY;
		return prefix + bucketName;
	}

	@Override
	public String fileName(String originalFilename) {
		return originalFilename;
	}
}

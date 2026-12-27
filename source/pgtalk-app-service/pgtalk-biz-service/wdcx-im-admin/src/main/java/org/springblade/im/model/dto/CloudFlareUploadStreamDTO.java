package org.springblade.im.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Tyd
 * @date 2022/01/10 9:54
 */
@NoArgsConstructor
@Data
public class CloudFlareUploadStreamDTO implements Serializable {


	/**
	 * url : https://storage.googleapis.com/zaid-test/Watermarks%20Demo/cf-ad-original.mp4
	 * meta : {"name":"My First Stream Video"}
	 */

	private String url;
	private Meta meta;

	@NoArgsConstructor
	@Data
	public static class Meta implements Serializable {
		/**
		 * name : My First Stream Video
		 */

		private String name;
	}
}

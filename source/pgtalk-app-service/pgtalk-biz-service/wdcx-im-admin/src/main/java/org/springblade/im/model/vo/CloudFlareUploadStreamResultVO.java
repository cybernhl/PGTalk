package org.springblade.im.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author Tyd
 * @date 2022/01/10 9:54
 */
@NoArgsConstructor
@Data
public class CloudFlareUploadStreamResultVO implements Serializable {


	/**
	 * result : {"uid":"9374d16baeee07f208ef291d5b3819c6","thumbnail":"https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/thumbnails/thumbnail.jpg","thumbnailTimestampPct":0,"readyToStream":false,"status":{"state":"downloading","errorReasonCode":"","errorReasonText":""},"meta":{"downloaded-from":"https://storage.googleapis.com/zaid-test/Watermarks%20Demo/cf-ad-original.mp4","name":"My First Stream Video"},"created":"2022-01-10T01:43:43.206135Z","modified":"2022-01-10T01:43:43.206135Z","size":9032701,"preview":"https://watch.videodelivery.net/9374d16baeee07f208ef291d5b3819c6","allowedOrigins":[],"requireSignedURLs":false,"uploaded":"2022-01-10T01:43:43.20611Z","uploadExpiry":null,"maxSizeBytes":null,"maxDurationSeconds":null,"duration":-1,"input":{"width":-1,"height":-1},"playback":{"hls":"https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.m3u8","dash":"https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.mpd"},"watermark":null}
	 * success : true
	 * errors : []
	 * messages : []
	 */

	private Result result;
	private boolean success;
	private List<?> errors;
	private List<?> messages;

	@NoArgsConstructor
	@Data
	public static class Result implements Serializable {
		/**
		 * uid : 9374d16baeee07f208ef291d5b3819c6
		 * thumbnail : https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/thumbnails/thumbnail.jpg
		 * thumbnailTimestampPct : 0
		 * readyToStream : false
		 * status : {"state":"downloading","errorReasonCode":"","errorReasonText":""}
		 * meta : {"downloaded-from":"https://storage.googleapis.com/zaid-test/Watermarks%20Demo/cf-ad-original.mp4","name":"My First Stream Video"}
		 * created : 2022-01-10T01:43:43.206135Z
		 * modified : 2022-01-10T01:43:43.206135Z
		 * size : 9032701
		 * preview : https://watch.videodelivery.net/9374d16baeee07f208ef291d5b3819c6
		 * allowedOrigins : []
		 * requireSignedURLs : false
		 * uploaded : 2022-01-10T01:43:43.20611Z
		 * uploadExpiry : null
		 * maxSizeBytes : null
		 * maxDurationSeconds : null
		 * duration : -1
		 * input : {"width":-1,"height":-1}
		 * playback : {"hls":"https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.m3u8","dash":"https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.mpd"}
		 * watermark : null
		 */

		private String uid;
		private String thumbnail;
		private int thumbnailTimestampPct;
		private boolean readyToStream;
		private Status status;
		private Meta meta;
		private String created;
		private String modified;
		private int size;
		private String preview;
		private boolean requireSignedURLs;
		private String uploaded;
		private Object uploadExpiry;
		private Object maxSizeBytes;
		private Object maxDurationSeconds;
		private int duration;
		private Input input;
		private Playback playback;
		private Object watermark;
		private List<?> allowedOrigins;

		@NoArgsConstructor
		@Data
		public static class Status implements Serializable {
			/**
			 * state : downloading
			 * errorReasonCode :
			 * errorReasonText :
			 */

			private String state;
			private String errorReasonCode;
			private String errorReasonText;
		}

		@NoArgsConstructor
		@Data
		public static class Meta implements Serializable {
			/**
			 * downloaded-from : https://storage.googleapis.com/zaid-test/Watermarks%20Demo/cf-ad-original.mp4
			 * name : My First Stream Video
			 */

			private String downloadedfrom;
			private String name;
		}

		@NoArgsConstructor
		@Data
		public static class Input implements Serializable {
			/**
			 * width : -1
			 * height : -1
			 */

			private int width;
			private int height;
		}

		@NoArgsConstructor
		@Data
		public static class Playback implements Serializable {
			/**
			 * hls : https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.m3u8
			 * dash : https://videodelivery.net/9374d16baeee07f208ef291d5b3819c6/manifest/video.mpd
			 */

			private String hls;
			private String dash;
		}
	}
}

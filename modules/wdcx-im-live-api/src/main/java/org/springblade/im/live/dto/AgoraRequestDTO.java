package org.springblade.im.live.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 声网请求
 *
 * @author Tyd
 * @date 2021/03/18 17:04
 */
@Data
@Builder
public class AgoraRequestDTO implements Serializable {


    /**
     * cname : httpClient463224
     * uid : 527841
     * clientRequest : {"token":"<token if any>","appsCollection":{"combinationPolicy":"storage_and_moderation"},"recordingConfig":{"channelType":0,"subscribeUidGroup":2,"streamTypes":1,"captureInterval":10},"moderationConfig":{"moderationStreamType":1,"vendor":"agora","callbackAddr":"http://xxxxx.com","errorHandlePolicy":"error_ignore","agoraApiParams":{"apiVersion":"v1","apiData":{"type":"PORN","callbackParam":{"cname":"httpClient463224"}}}},"storageConfig":{"vendor":2,"region":3,"bucket":"xxxxx","secretKey":"xxxxx","accessKey":"xxxxxxf","fileNamePrefix":["directory1","directory2"],"errorHandlePolicy":"error_abort"}}
     */

    private String cname;
    private String uid;
    private ClientRequest clientRequest;

    @Data
    @Builder
    public static class ClientRequest implements Serializable {
        /**
         * token : <token if any>
         * resourceExpiredHour : 72
         * appsCollection : {"combinationPolicy":"storage_and_moderation"}
         * recordingConfig : {"channelType":0,"subscribeUidGroup":2,"streamTypes":1,"captureInterval":10}
         * moderationConfig : {"moderationStreamType":1,"vendor":"agora","callbackAddr":"http://xxxxx.com","errorHandlePolicy":"error_ignore","agoraApiParams":{"apiVersion":"v1","apiData":{"type":"PORN","callbackParam":{"cname":"httpClient463224"}}}}
         * storageConfig : {"vendor":2,"region":3,"bucket":"xxxxx","secretKey":"xxxxx","accessKey":"xxxxxxf","fileNamePrefix":["directory1","directory2"],"errorHandlePolicy":"error_abort"}
         */

        private String token;
        private Integer resourceExpiredHour;
        private AppsCollection appsCollection;
        private RecordingConfig recordingConfig;
        private ModerationConfig moderationConfig;
        private StorageConfig storageConfig;
		private RecordingFileConfig recordingFileConfig;
		private StreamSubscribe streamSubscribe;
		private ExtensionServiceConfig extensionServiceConfig;

        @Data
        @Builder
        public static class AppsCollection implements Serializable {
            /**
             * combinationPolicy : storage_and_moderation
             */

            private String combinationPolicy;
        }

		@Data
		@Builder
		public static class RecordingConfig implements Serializable {
            /**
             * channelType : 0
             * subscribeUidGroup : 2
             * streamTypes : 1
             * captureInterval : 10
			 * maxIdleTime : 30
			 * audioProfile : 1
			 * videoStreamType : 0
			 * transcodingConfig : {"height":640,"width":360,"bitrate":500,"fps":15,"mixedVideoLayout":1,"backgroundColor":"#FF0000"}
			 * subscribeVideoUids : ["123","456"]
			 * subscribeAudioUids : ["123","456"]
             */

            private Integer channelType;
            private Integer subscribeUidGroup;
            private Integer streamTypes;
            private Integer captureInterval;
			private Integer maxIdleTime;
			private Integer audioProfile;
			private Integer videoStreamType;
			private TranscodingConfig transcodingConfig;
			private String privateParams;
			private List<String> subscribeVideoUids;
			private List<String> subscribeAudioUids;

			@Data
			@Builder
			public static class PrivateParams implements Serializable {
				private boolean correctEXTINF;
			}

			@Data
			@Builder
			public static class TranscodingConfig implements Serializable {
				/**
				 * height : 640
				 * width : 360
				 * bitrate : 500
				 * fps : 15
				 * mixedVideoLayout : 1
				 * backgroundColor : #FF0000
				 */

				private Integer height;
				private Integer width;
				private Integer bitrate;
				private Integer fps;
				private Integer mixedVideoLayout;
				private String backgroundColor;
			}
		}

		@Data
        @Builder
		public static class ModerationConfig implements Serializable {
            /**
             * moderationStreamType : 1
             * vendor : agora
             * callbackAddr : http://xxxxx.com
             * errorHandlePolicy : error_ignore
             * agoraApiParams : {"apiVersion":"v1","apiData":{"type":"PORN","callbackParam":{"cname":"httpClient463224"}}}
             */

            private int moderationStreamType;
            private String vendor;
            private String callbackAddr;
            private String errorHandlePolicy;
            private AgoraApiParams agoraApiParams;

			@Data
            @Builder
			public static class AgoraApiParams implements Serializable {
                /**
                 * apiVersion : v1
                 * apiData : {"type":"PORN","callbackParam":{"cname":"httpClient463224"}}
                 */

                private String apiVersion;
                private ApiData apiData;

                @Data
                @Builder
				public static class ApiData implements Serializable {
                    /**
                     * type : PORN
                     * callbackParam : {"cname":"httpClient463224"}
                     */

                    private String type;
                    private CallbackParam callbackParam;

                    @Data
                    @Builder
                    public static class CallbackParam implements Serializable {
                        /**
                         * cname : httpClient463224
                         */

                        private String cname;
                        private Long recordId;
                    }
                }
            }
        }

        @Data
        @Builder
		public static class StorageConfig implements Serializable {
            /**
             * vendor : 2
             * region : 3
             * bucket : xxxxx
             * secretKey : xxxxx
             * accessKey : xxxxxxf
             * fileNamePrefix : ["directory1","directory2"]
             * errorHandlePolicy : error_abort
             */

            private int vendor;
            private int region;
            private String bucket;
            private String secretKey;
            private String accessKey;
            private String errorHandlePolicy;
            private List<String> fileNamePrefix;
        }

        @Data
		@Builder
		public static class RecordingFileConfig implements Serializable {

			private List<String> avFileType;
		}

		@Data
		@Builder
		public static class StreamSubscribe implements Serializable {

			private AudioUidList audioUidList;
			private VideoUidList videoUidList;

			@Data
			@Builder
			public static class AudioUidList implements Serializable {
				private List<String> subscribeAudioUids;
			}

			@Data
			@Builder
			public static class VideoUidList implements Serializable {
				private List<String> subscribeVideoUids;
			}
		}
	}

	@Builder
	@Data
	public static class ExtensionServiceConfig {


		/**
		 * errorHandlePolicy : error_abort
		 * extensionServices : [{"serviceName":"web_recorder_service","errorHandlePolicy":"error_abort","serviceParam":{"url":"https://xxxxx","audioProfile":0,"videoWidth":1280,"videoHeight":720,"maxRecordingHour":72}}]
		 */

		private String errorHandlePolicy;
		private List<ExtensionServices> extensionServices;

		@Builder
		@Data
		public static class ExtensionServices implements Serializable {
			/**
			 * serviceName : web_recorder_service
			 * errorHandlePolicy : error_abort
			 * serviceParam : {"url":"https://xxxxx","audioProfile":0,"videoWidth":1280,"videoHeight":720,"maxRecordingHour":72}
			 */

			private String serviceName;
			private String errorHandlePolicy;
			private ServiceParam serviceParam;

			@Builder
			@Data
			public static class ServiceParam implements Serializable {
				/**
				 * url : https://xxxxx
				 * audioProfile : 0
				 * videoWidth : 1280
				 * videoHeight : 720
				 * maxRecordingHour : 72
				 */

				private String url;
				private int audioProfile;
				private int videoWidth;
				private int videoHeight;
				private int maxRecordingHour;
			}
		}
	}
}

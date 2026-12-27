package org.springblade.live.agora.modle;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 声网回调
 *
 * @author Tyd
 * @date 2021/03/19 10:18
 */
@NoArgsConstructor
@Data
public class AgoraCallbackVO implements Serializable {


    /**
     * requestId : 38f8e3cfdc474cd56fc1ceba380d7e1a_1652693284_b5813fe2ae4fa5cdfe5abd8fef82526f
     * callbackParam : {"cname":"httpClient463224"}
     * checksum : 75ee98849119c2ad4ec2aef58f178fd8
     * object : 38f8e3cfdc474cd56fc1ceba380d7e1a_httpClient463224__uid_s_91__uid_e_video_20200413081128672.rgb
     * code : 200
     * msg : Moderation complete
     * channelName : httpClient463224
     * userId : 91
     * results : {"porn":{"outputs":{"neutral":0.915607393,"porn":0.082511887,"sexy":0.00188077823},"scene":"neutral"}}
     * suggestion : pass
     */

    private String requestId;
    private CallbackParam callbackParam;
    private String checksum;
    private String object;
    private int code;
    private String msg;
    private String channelName;
    private String userId;
    private Results results;
    private String suggestion;

    @NoArgsConstructor
    @Data
    public static class CallbackParam implements Serializable {
        /**
         * cname : httpClient463224
         */

        private String cname;

		private Long recordId;
    }

    @NoArgsConstructor
    @Data
    public static class Results implements Serializable {
        /**
         * porn : {"outputs":{"neutral":0.915607393,"porn":0.082511887,"sexy":0.00188077823},"scene":"neutral"}
         */

        private Porn porn;

        @NoArgsConstructor
        @Data
        public static class Porn implements Serializable {
            /**
             * outputs : {"neutral":0.915607393,"porn":0.082511887,"sexy":0.00188077823}
             * scene : neutral
             */

            private Outputs outputs;
            private String scene;

            @NoArgsConstructor
            @Data
            public static class Outputs implements Serializable {
                /**
                 * neutral : 0.915607393
                 * porn : 0.082511887
                 * sexy : 0.00188077823
                 */

                private double neutral;
                private double porn;
                private double sexy;
            }
        }
    }
}

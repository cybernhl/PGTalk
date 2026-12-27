package org.springblade.im.push.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * 推送请求
 *
 * @author Tyd
 * @date 2021/06/29 9:38
 */
@NoArgsConstructor
@Data
public class PushServerDTO implements Serializable {


    /**
     * ApiKey : ac899459-ceb8-4431-b56f-3aab027e0ed5
     * DeviceId : 21912
     * Title : Title
     * Message : 訊息內容
     * Type : 0
     * Badge : 1
     * ClientTime : 2021-06-28 14:22:00
     * CustomField : {}
     */

    private String ApiKey;
    private Object DeviceId;
    private String Title;
    private String Message;
    private int Type;
    private Object Badge;
    private String ClientTime;
    private Map<String, String> CustomField;
}

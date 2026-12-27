package org.springblade.mongo.model.document;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;


@Data
@Document(collection = "LiveMessage")
public class LiveMessage implements Serializable {

    private String id;

    //  所属直播記錄ID
    private Long belongRecordId;
    //	发送者
    private Long fromId;
    //	头像资料
    private String headUrl;
	//	发送昵称
	private String fromName;
    //	接收者
    private Long destId;
    //	消息体内容
    private String content;
    //	消息类型 0 系統消息 1 普通消息 2 禮物消息 3 踢人 4 禁言 5 解除禁言 6 點讚 7 關注
    private Integer messageType;
    //	发送时间
    private Long sendTime;
    //	消息额外字段
    private String extra;
	// 官方標籤
	private int isOfficialStar;

}

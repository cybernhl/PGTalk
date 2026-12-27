package org.springblade.im.store.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@SuppressWarnings("serial")
@Document(collection = "ImMessage")
public class MessageObject implements java.io.Serializable {
    private String id;
    private Integer version;
    //	设备类型
    private Integer devType;
    //  所属用户ID
    private Long belongUserId;
    //	位置id
    private Integer geoId;
    //	消息ID
    private String msgId;
    //	发送者
    private Long fromId;
    //	对象类型
    private Integer fromType;
    //	头像资料
    private String imageIconUrl;
    //	接收者
    private Long destId;
    //	发送昵称
    private String fromName;
    //	消息体内容
    private String content;
    //	消息类型
    private Integer messageType;
    //	发送时间
    private Long sendTime;
    //	接收时间
    private Long receiveTime;
    //	消息发送状态
    private Integer status;
    //	已读数量
    private Integer readCount;
    //	是否已读
    private Integer isRead;
    //	是否已阅
    private Integer isFired;
    //	是否已删除
    private Integer isDelete;
    //	消息额外字段
    private String extra;
    //	是否阅后即焚的消息
    private Integer isSnapChat;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getDevType() {
        return devType;
    }

    public void setDevType(Integer devType) {
        this.devType = devType;
    }

    public Integer getGeoId() {
        return geoId;
    }

    public void setGeoId(Integer geoId) {
        this.geoId = geoId;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public Long getFromId() {
        return fromId;
    }

    public void setFromId(Long fromId) {
        this.fromId = fromId;
    }

    public Integer getFromType() {
        return fromType;
    }

    public void setFromType(Integer fromType) {
        this.fromType = fromType;
    }

    public String getImageIconUrl() {
        return imageIconUrl;
    }

    public void setImageIconUrl(String imageIconUrl) {
        this.imageIconUrl = imageIconUrl;
    }

    public Long getDestId() {
        return destId;
    }

    public void setDestId(Long destId) {
        this.destId = destId;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getMessageType() {
        return messageType;
    }

    public void setMessageType(Integer messageType) {
        this.messageType = messageType;
    }

    public Long getSendTime() {
        return sendTime;
    }

    public void setSendTime(Long sendTime) {
        this.sendTime = sendTime;
    }

    public Long getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Long receiveTime) {
        this.receiveTime = receiveTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getReadCount() {
        return readCount;
    }

    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }

    public Integer getIsRead() {
        return isRead;
    }

    public void setIsRead(Integer isRead) {
        this.isRead = isRead;
    }

    public Integer getIsFired() {
        return isFired;
    }

    public void setIsFired(Integer isFired) {
        this.isFired = isFired;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public Long getBelongUserId() {
        return belongUserId;
    }

    public void setBelongUserId(Long belongUserId) {
        this.belongUserId = belongUserId;
    }

    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        this.extra = extra;
    }

    public Integer getIsSnapChat() {
        return isSnapChat;
    }

    public void setIsSnapChat(Integer isSnapChat) {
        this.isSnapChat = isSnapChat;
    }
}

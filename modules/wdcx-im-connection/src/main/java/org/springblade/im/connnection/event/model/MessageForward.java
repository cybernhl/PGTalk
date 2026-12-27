package org.springblade.im.connnection.event.model;


import org.springblade.common.mq.entity.ImMessage;

/**
 * @author Tyd
 * @date 2020/08/26 9:23
 */
public class MessageForward {

	private Integer forwardSize;
	private Integer forwardIndex;
	private long batchId;
	private ImMessage message;

	public Integer getForwardSize() {
		return forwardSize;
	}

	public void setForwardSize(Integer forwardSize) {
		this.forwardSize = forwardSize;
	}

	public Integer getForwardIndex() {
		return forwardIndex;
	}

	public void setForwardIndex(Integer forwardIndex) {
		this.forwardIndex = forwardIndex;
	}

	public long getBatchId() {
		return batchId;
	}

	public void setBatchId(long batchId) {
		this.batchId = batchId;
	}

	public ImMessage getMessage() {
		return message;
	}

	public void setMessage(ImMessage message) {
		this.message = message;
	}
}

package org.springblade.im.common.tool.parameter;

import java.io.Serializable;

public class ResponseData implements Serializable {
	/**
	 *
	 */
	private static final long serialVersionUID = 9063661388893068384L;
	private int code;
	private Object data;

	public int getCode() {
		return this.code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public Object getData() {
		return this.data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public boolean isOk() {
		return code == 1;
	}

}

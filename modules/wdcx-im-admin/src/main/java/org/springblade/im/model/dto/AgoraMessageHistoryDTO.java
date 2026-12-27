package org.springblade.im.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 聲網歷史消息
 *
 * @author Tyd
 * @date 2021/11/17 16:42
 */
@Accessors(chain = true)
@NoArgsConstructor
@Data
public class AgoraMessageHistoryDTO implements Serializable {


	/**
	 * filter : {"destination":"userA","start_time":"2019-08-01T01:22:10Z","end_time":"2019-08-01T01:32:10Z"}
	 * offset : 100
	 * limit : 20
	 * order : asc
	 */

	private Filter filter;
	private int offset;
	private int limit;
	private String order;

	@NoArgsConstructor
	@Data
	public static class Filter implements Serializable {
		/**
		 * destination : userA
		 * start_time : 2019-08-01T01:22:10Z
		 * end_time : 2019-08-01T01:32:10Z
		 */
		private String source;
		private String destination;
		private String start_time;
		private String end_time;
	}
}

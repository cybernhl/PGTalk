package org.springblade.mongo.model.document;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Tyd
 * @date 2021/03/17 17:26
 */
@Getter
@Setter
@ToString
public class FeedDocVo extends FeedDoc {

    /**
     * 是否追踪：0： 否， 1： 已追踪 2: 自己的life或者好友
     */
    private int subscribeStatus;

    private Integer praiseTotal;

    //0 未點贊 1 點贊
    private Integer isPraise;

	private Integer commentTotal;
}

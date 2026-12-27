package org.springblade.friend.model.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 推荐好友
 *
 * @author Tyd
 * @date 2020/12/21 9:19
 */
@Getter
@Setter
public class RecommendFriendVo {

    private List<Long> userIds;

	private String applyRemark;
}

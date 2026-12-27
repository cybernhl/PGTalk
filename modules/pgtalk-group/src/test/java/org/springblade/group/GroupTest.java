package org.springblade.group;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.test.BladeSpringRunner;
import org.springblade.group.service.GroupMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author Tyd
 * @date 2021/06/11 9:56
 */
@RunWith(BladeSpringRunner.class)
@SpringBootTest(classes = GroupApplication.class)
@BladeBootTest(appName = LauncherConstant.APPLICATION_IM_GROUP_NAME, profile = "dev", enableLoader = true)
public class GroupTest {

	@Autowired
	private GroupMemberService groupMemberService;

	@Test
	public void test() {

		groupMemberService.updateGroupHeadV2(1);

	}

}

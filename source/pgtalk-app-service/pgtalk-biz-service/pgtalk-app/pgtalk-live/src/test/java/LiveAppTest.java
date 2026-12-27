import org.junit.Test;
import org.junit.runner.RunWith;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.test.BladeSpringRunner;
import org.springblade.core.tool.utils.ThreadUtil;
import org.springblade.live.LiveApplication;
import org.springblade.live.service.AgoraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.TimeUnit;

@RunWith(BladeSpringRunner.class)
@SpringBootTest(classes = LiveApplication.class)
@BladeBootTest(appName = "pgTalk-live", profile = "dev", enableLoader = true)
public class LiveAppTest {

	@Autowired
	private AgoraService agoraService;

	@Test
	public void test() {

		agoraService.startDetectYellow("21912", 1L);
		ThreadUtil.sleep(TimeUnit.MINUTES.toMillis(5));

	}
}

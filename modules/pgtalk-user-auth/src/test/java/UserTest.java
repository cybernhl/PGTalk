import org.junit.Test;
import org.springblade.common.utils.AESUtil;

/**
 * @author Tyd
 * @date 2021/07/14 15:49
 */
public class UserTest {

	@Test
	public void test() throws Exception {
		System.out.println(AESUtil.decrypt("WQnfnNRhH6dgJ4K1tiOcRA==", AESUtil.PUBLIC_KEY, AESUtil.PUBLIC_IV));
	}
}

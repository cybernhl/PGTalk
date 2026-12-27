import org.junit.Test;
import org.springblade.third.utils.RasUtils;
import org.springblade.third.utils.RsaKeyHelper;

import java.security.PrivateKey;
import java.security.PublicKey;

/**
 * @author Tyd
 * @date 2021/07/15 15:59
 */
public class TestRAS {

	private static final String pugbKeyPath="C:\\Users\\Administrator\\Desktop\\自动实名认证\\publicKey.pem";

	private static final String priKeyPath="C:\\Users\\Administrator\\Desktop\\自动实名认证\\private.key";

	@Test
	public void testGetRas() throws Exception {
		RsaKeyHelper helper = new RsaKeyHelper();
		PrivateKey privateKey = helper.getPrivateKey(priKeyPath);
//		PublicKey publicKey = helper.getPublicKey(pugbKeyPath);


	}
}

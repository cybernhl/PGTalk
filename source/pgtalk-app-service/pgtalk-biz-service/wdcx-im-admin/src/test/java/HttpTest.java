import com.fasterxml.jackson.databind.JsonNode;
import org.springblade.core.http.HttpRequest;

/**
 * @author Tyd
 * @date 2021/01/22 20:23
 */
public class HttpTest {
	public static void main(String[] args) {
		String url = "https://api.agora.io/dev/v1/channel/user/0531a2f66e92499e8ef6aa71fd934623/10000011";
//		String url = "https://api.agora.io/dev/v1/channel/user/property/97697848b6d64e9e96b31b851ec0f856/10138927/10138927";
		JsonNode jsonNode = HttpRequest.get(url)
			.baseAuth("6c0e945585854be9992cf097f4268738", "7a3dc7ed68f9422bbbb50bd54c4fd90c")
			.execute().asJsonNode();
		System.out.println(jsonNode.toString());
	}
}

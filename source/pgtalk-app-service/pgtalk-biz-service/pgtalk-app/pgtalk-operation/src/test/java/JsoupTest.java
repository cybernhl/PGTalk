import lombok.SneakyThrows;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.Test;
import org.springblade.common.utils.GoogleTranslate;
import org.springblade.core.tool.utils.FileUtil;
import org.springblade.core.tool.utils.PlaceholderUtil;

import java.io.File;

/**
 * @author Tyd
 * @date 2021/10/21 10:37
 */
public class JsoupTest {

	@SneakyThrows
	@Test
	public void test() {

		String ipAddress = "161.117.231.119";
		String ipAddressUrl = "https://ip.cn/ip/${ipAddress}.html";
		String url = PlaceholderUtil.getDefaultResolver().resolve(ipAddressUrl, ipAddress);
		Document document = Jsoup.connect(url).timeout(2000).get();
		Element address = document.getElementById("tab0_address");
		System.out.println(address.text());
	}

	@SneakyThrows
	@Test
	public void test1() {

		String content = "INSERT INTO `imdb`.`buss_area_info`(`chineseName`, `code`, `land`, `nationalName`, `createTime`) VALUES ('%s', '%s', '歐洲', '%s',  now());";
		String string = FileUtil.readToString(new File("E:\\test"));

		String[] split = string.split("\\r\\n");

		GoogleTranslate instance = GoogleTranslate.getInstance();
		for (int i = 0; i < split.length; i++) {
			int j = i * 3;
			String country = split[j];
			String area = "+" + split[j + 2];
			String translateText = country;
			System.out.println(String.format(content, country, area, translateText));
			System.out.println();
		}
	}
}

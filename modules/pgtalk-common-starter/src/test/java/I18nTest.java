import org.springblade.common.utils.GoogleTranslate;

/**
 * 國際化翻譯
 *
 * @author Tyd
 * @date 2020/11/05 10:34
 */
public class I18nTest {

    public static void main(String[] args) {
        String path = System.getProperty("user.dir");
		System.out.println(path);
        path = path + "/pgtalk-biz-service/pgtalk-app/pgtalk-common-starter/src/main/resources";
		System.out.println(path);
        GoogleTranslate.i18nWrite(path, "qr_code_info_no_exist", "此条码信息不存在");
    }
}

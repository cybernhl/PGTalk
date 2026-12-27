import cn.hutool.core.io.FileUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springblade.common.utils.NumberUtils;
import org.springblade.core.excel.listener.DataListener;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.im.common.tool.utils.DateUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Tyd
 * @date 2021/07/14 15:49
 */
public class UserTest {

	@Data
	public static class ThirdAccount {

		@ExcelProperty("用戶ID")
		private String userId;
		@ExcelProperty("特店帳單顯示名稱")
		private String name;
	}

	@Data
	@HeadRowHeight(20)
	@ContentRowHeight(18)
	public static class ThirdAccountVO {

		@ExcelProperty("用戶ID")
		private String userId;

		@ExcelProperty("應用名")
		@ColumnWidth(25)
		private String name;

		@ExcelProperty("APPID")
		@ColumnWidth(25)
		private String appId;

		@ExcelProperty("DATAKEY")
		@ColumnWidth(50)
		private String dataKey;

		@ExcelProperty("SECRETKEY")
		@ColumnWidth(50)
		private String secretKey;
	}

	@Test
	public void test() throws Exception {
		File excel = new File("D:\\Downloads\\16416815865830_PG名單_艋舺夜市.xlsx");
		DataListener<ThirdAccount> dataListener = new DataListener<>();
		ExcelReaderBuilder read = EasyExcel.read(excel, ThirdAccount.class, dataListener);
		read.doReadAll();
		List<ThirdAccount> dataList = dataListener.getDataList();
		String merchantSql = "INSERT INTO `imdb`.`im_merchant_manager` ( `mch_id`, `user_id`, `name`, `secret_key`, `data_key`, `domain`, `create_time`, `update_time`, `aes_new`, `open_add`, `open_reduce`) VALUES ('${}', ${}, '${}', '${}', '${}', '', '${}', '${}', 1, 0, 0);\n";
		String applicationSql = "INSERT INTO `imdb`.`im_application_manager` ( `app_id`, `name`, `secret_key`, `data_key`, `domain`, `create_time`, `update_time`, `aes_new`) VALUES ('${}', '${}', '${}', '${}', '', '${}', '${}', 1);\n";
		LocalDateTime now = LocalDateTime.now();
		String dateTime = DateUtils.formatDateTime(now);

		String filepath = "D:\\sql.txt";

		String excelPath = "D:\\PG名單.xlsx";

		List<ThirdAccountVO> list = new ArrayList<>();

		try (BufferedWriter bf = new BufferedWriter(new FileWriter(filepath))) {
			for (ThirdAccount thirdAccount : dataList) {
				String userId = thirdAccount.getUserId();
				if (Func.isBlank(userId)) {
					continue;
				}
				String dataKey = AesUtil.genAesKey().toUpperCase();
				String secretKey = AesUtil.genAesKey().toUpperCase();
				String appId = StringUtils.substring(AesUtil.genAesKey(), 14).toUpperCase();
				String name = thirdAccount.getName();
				String merchant = PlaceholderUtil.getDefaultResolver().resolve(merchantSql, appId, userId, name, secretKey, dataKey, dateTime, dateTime);
				String application = PlaceholderUtil.getDefaultResolver().resolve(applicationSql, appId, name, secretKey, dataKey, dateTime, dateTime);
				bf.append(merchant);
				bf.append(application);

				ThirdAccountVO thirdAccountVO = new ThirdAccountVO();
				thirdAccountVO.setUserId(userId);
				thirdAccountVO.setName(name);
				thirdAccountVO.setAppId(appId);
				thirdAccountVO.setDataKey(dataKey);
				thirdAccountVO.setSecretKey(secretKey);
				list.add(thirdAccountVO);
			}
		} catch (Exception e) {
		}

		ExcelWriterBuilder write = EasyExcel.write(excelPath, ThirdAccountVO.class);
		write.sheet(1).doWrite(list);
	}

	@Test
	public void 直播頭像修改命名() {
		String sourcePath = "D:\\Downloads\\大頭貼";

		String targetPath = "F:\\robot\\";

		AtomicInteger index = new AtomicInteger(189);

		List<File> list = FileUtil.loopFiles(sourcePath);

		list.stream().forEach(file -> {
			String filePath = targetPath + "pgtalk_head_icon_" + NumberUtils.format(7, index.get()) + ".jpeg";
			FileUtil.move(file, new File(filePath), true);
			index.getAndIncrement();
		});

	}
}

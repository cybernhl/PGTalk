package org.springblade.im.util;

import lombok.extern.slf4j.Slf4j;

import java.io.*;

/**
 * Csv生成
 *
 * @author Tyd
 * @date 2021/03/15 14:09
 */
@Slf4j
public class CsvUtil {

	/**
	 * 生成csv文件
	 * @param fileName
	 * @param filePath
	 * @param result
	 */
	public static void generateCsvFile(String fileName, String filePath, String result){
		File csvFile = null;
		BufferedWriter csvWriter = null;
		try {
			csvFile = new File(filePath + File.separator + fileName);
			File parent = csvFile.getParentFile();
			if (parent != null && !parent.exists()) {
				parent.mkdirs();
			}
			csvFile.createNewFile();
			// GB2312使正确读取分隔符","
			csvWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(csvFile), "UTF-8"), 1024);
			// 写入文件内容
			csvWriter.write(result);
			csvWriter.flush();
		} catch (Exception e) {
			log.error("生成csv文件失败:" + e.getMessage(), e);
		} finally {
			try {
				csvWriter.close();
			} catch (IOException e) {
				log.error("生成csv文件失败:" + e.getMessage(), e);
			}
		}
	}
}

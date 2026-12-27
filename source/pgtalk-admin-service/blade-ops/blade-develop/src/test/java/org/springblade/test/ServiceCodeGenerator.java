package org.springblade.test;

import org.springblade.core.tool.utils.Func;
import org.springblade.develop.support.BladeCodeGenerator;

/**
 * @author Tyd
 * @date 2021/05/31 17:44
 */
public class ServiceCodeGenerator {

	public static void main(String[] args) {
		BladeCodeGenerator generator = new BladeCodeGenerator();
		// 设置数据源
		DataSourceProperties properties = new DataSourceProperties();

		generator.setDriverName(properties.driverName);
		generator.setUrl("jdbc:mysql://" + properties.ip + ":3306/" + properties.database + "?useUnicode=true&useSSL=false&characterEncoding=utf8&serverTimezone=UTC");
		generator.setUsername(properties.username);
		generator.setPassword(properties.password);
		// 设置基础配置
		generator.setSystemName("系统模块");
		generator.setCodeName("模块名称");
		generator.setServiceName("serviceName");
		generator.setPackageName("org.springblade.im");
		generator.setPackageDir("pgtalk-biz-service/wdcx-im-admin");
		generator.setPackageWebDir("wdcx-biz/pgtalk-biz-service/wdcx-im-admin");
		generator.setTablePrefix(Func.toStrArray("im_"));
		generator.setIncludeTables(Func.toStrArray("im_official_star"));
		// 设置是否继承基础业务字段
		generator.setHasSuperEntity(false);
		// 设置是否开启包装器模式
		generator.setHasWrapper(false);
		generator.run();
	}

	private static class DataSourceProperties {
		private final String ip = "192.168.2.22";
		private final String database = "imdb";
		private final String username = "root";
		private final String password = "wdcx";
		private final String driverName = "com.mysql.jdbc.Driver";
	}
}

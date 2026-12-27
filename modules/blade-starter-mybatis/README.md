# blade-starter-mybatis

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-mybatis`（org.springblade:blade-starter-mybatis:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

MyBatis-Plus 資料存取、Spring Boot starter 封裝

- Java 檔：25 個
- 主要 package：`org.springblade.core.mp`、`org.springblade.core.mp.base`、`org.springblade.core.mp.config`、`org.springblade.core.mp.injector`、`org.springblade.core.mp.intercept`、`org.springblade.core.mp.mapper`
- 內部依賴：`blade-core-auto`、`blade-starter-auth`

原碼在 `source/pgtalk-tool-service/blade-starter-mybatis/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


# blade-starter-transaction

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-transaction`（org.springblade:blade-starter-transaction:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

分散式事務（Seata）、Spring Boot starter 封裝

- Java 檔：2 個
- 主要 package：`org.springblade.core.transaction.annotation`、`org.springblade.core.transaction.config`
- Spring Boot 入口：`SeataCloudApplication`
- 內部依賴：`blade-core-auto`、`blade-starter-mybatis`

原碼在 `source/pgtalk-tool-service/blade-starter-transaction/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


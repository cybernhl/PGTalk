# blade-scope-api

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-service-api/blade-scope-api`（org.springblade:blade-scope-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

對外 API 介面定義

- Java 檔：9 個
- 主要 package：`org.springblade.system.cache`、`org.springblade.system.config`、`org.springblade.system.feign`、`org.springblade.system.handler`
- 內部依賴：`blade-core-auto`、`blade-core-secure`、`blade-starter-cache`、`blade-starter-datascope`、`blade-starter-mybatis`、`blade-starter-tenant`

原碼在 `source/pgtalk-admin-service/blade-service-api/blade-scope-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


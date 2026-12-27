# blade-user-api

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-service-api/blade-user-api`（org.springblade:blade-user-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

使用者、對外 API 介面定義

- Java 檔：12 個
- 主要 package：`org.springblade.system.user.cache`、`org.springblade.system.user.entity`、`org.springblade.system.user.enums`、`org.springblade.system.user.feign`、`org.springblade.system.user.vo`
- 內部依賴：`blade-core-auto`、`blade-starter-cache`、`blade-starter-mybatis`、`blade-starter-tenant`

原碼在 `source/pgtalk-admin-service/blade-service-api/blade-user-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


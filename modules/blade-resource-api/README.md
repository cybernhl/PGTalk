# blade-resource-api

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops-api/blade-resource-api`（org.springblade:blade-resource-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

對外 API 介面定義

- Java 檔：11 個
- 主要 package：`org.springblade.resource.entity`、`org.springblade.resource.enums`、`org.springblade.resource.feign`、`org.springblade.resource.utils`、`org.springblade.resource.vo`
- 內部依賴：`blade-core-auto`、`blade-starter-mybatis`、`blade-starter-sms`、`blade-starter-tenant`

原碼在 `source/pgtalk-admin-service/blade-ops-api/blade-resource-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


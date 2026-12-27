# blade-desk

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-service/blade-desk`（org.springblade:blade-desk:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：13 個
- 主要 package：`org.springblade.desk`、`org.springblade.desk.controller`、`org.springblade.desk.entity`、`org.springblade.desk.feign`、`org.springblade.desk.mapper`、`org.springblade.desk.service`
- 內部依賴：`blade-common`、`blade-core-boot`、`blade-desk-api`、`blade-dict-api`、`blade-flow-api`、`blade-scope-api`、`blade-starter-api-crypto`、`blade-starter-metrics`、`blade-starter-oss`、`blade-starter-swagger`、`blade-starter-tenant`、`blade-user-api`

原碼在 `source/pgtalk-admin-service/blade-service/blade-desk/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


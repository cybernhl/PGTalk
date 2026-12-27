# blade-system

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-service/blade-system`（org.springblade:blade-system:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

系統管理（字典、參數、權限等）

- Java 檔：83 個
- 主要 package：`org.springblade.system`、`org.springblade.system.controller`、`org.springblade.system.excel`、`org.springblade.system.feign`、`org.springblade.system.mapper`、`org.springblade.system.service`
- 內部依賴：`blade-common`、`blade-core-boot`、`blade-dict-api`、`blade-scope-api`、`blade-starter-api-crypto`、`blade-starter-excel`、`blade-starter-metrics`、`blade-starter-swagger`、`blade-starter-tenant`、`blade-system-api`、`blade-user-api`

原碼在 `source/pgtalk-admin-service/blade-service/blade-system/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


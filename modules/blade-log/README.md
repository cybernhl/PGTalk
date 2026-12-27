# blade-log

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-log`（org.springblade:blade-log:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

日誌

- Java 檔：14 個
- 主要 package：`org.springblade.core.log`、`org.springblade.core.log.controller`、`org.springblade.core.log.feign`、`org.springblade.core.log.mapper`、`org.springblade.core.log.service`
- 內部依賴：`blade-common`、`blade-core-boot`、`blade-starter-metrics`、`blade-starter-tenant`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-log/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


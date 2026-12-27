# blade-report

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-report`（org.springblade:blade-report:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

報表

- Java 檔：2 個
- 主要 package：`org.springblade.report`、`org.springblade.report.config`
- 內部依賴：`blade-common`、`blade-core-boot`、`blade-starter-metrics`、`blade-starter-report`、`blade-starter-tenant`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-report/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


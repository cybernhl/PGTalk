# blade-turbine

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-turbine`（org.springblade:blade-turbine:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：1 個
- 主要 package：`org.springblade.trubine`
- 內部依賴：`blade-common`、`blade-core-cloud`、`blade-core-launch`、`blade-core-tool`、`blade-starter-metrics`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-turbine/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


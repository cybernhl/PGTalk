# blade-starter-metrics

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-metrics`（org.springblade:blade-starter-metrics:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

指標監控、Spring Boot starter 封裝

- Java 檔：3 個
- 主要 package：`org.springblade.core.metrics.druid`、`org.springblade.core.metrics.sentinel`
- 內部依賴：`blade-core-auto`

原碼在 `source/pgtalk-tool-service/blade-starter-metrics/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


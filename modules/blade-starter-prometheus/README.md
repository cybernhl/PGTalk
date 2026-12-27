# blade-starter-prometheus

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-prometheus`（org.springblade:blade-starter-prometheus:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Prometheus 指標、Spring Boot starter 封裝

- Java 檔：9 個
- 主要 package：`org.springblade.core.prometheus.config`、`org.springblade.core.prometheus.data`、`org.springblade.core.prometheus.endpoint`、`org.springblade.core.prometheus.service`
- 內部依賴：`blade-core-auto`、`blade-core-launch`、`blade-starter-metrics`

原碼在 `source/pgtalk-tool-service/blade-starter-prometheus/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


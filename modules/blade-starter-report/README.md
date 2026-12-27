# blade-starter-report

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-report`（org.springblade:blade-starter-report:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

報表、Spring Boot starter 封裝

- Java 檔：12 個
- 主要 package：`org.springblade.core.report.config`、`org.springblade.core.report.datasource`、`org.springblade.core.report.endpoint`、`org.springblade.core.report.entity`、`org.springblade.core.report.mapper`、`org.springblade.core.report.props`
- 內部依賴：`blade-core-auto`、`blade-starter-mybatis`

原碼在 `source/pgtalk-tool-service/blade-starter-report/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


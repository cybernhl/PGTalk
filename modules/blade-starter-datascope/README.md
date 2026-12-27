# blade-starter-datascope

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-datascope`（org.springblade:blade-starter-datascope:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

資料權限範圍、Spring Boot starter 封裝、資料

- Java 檔：12 個
- 主要 package：`org.springblade.core.datascope.annotation`、`org.springblade.core.datascope.config`、`org.springblade.core.datascope.constant`、`org.springblade.core.datascope.enums`、`org.springblade.core.datascope.exception`、`org.springblade.core.datascope.handler`
- 內部依賴：`blade-core-auto`、`blade-starter-cache`、`blade-starter-mybatis`

原碼在 `source/pgtalk-tool-service/blade-starter-datascope/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


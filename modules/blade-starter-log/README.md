# blade-starter-log

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-log`（org.springblade:blade-starter-log:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

日誌、Spring Boot starter 封裝

- Java 檔：35 個
- 主要 package：`org.springblade.core.log.annotation`、`org.springblade.core.log.aspect`、`org.springblade.core.log.config`、`org.springblade.core.log.constant`、`org.springblade.core.log.error`、`org.springblade.core.log.event`
- 內部依賴：`blade-core-auto`、`blade-core-cloud`

原碼在 `source/pgtalk-tool-service/blade-starter-log/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


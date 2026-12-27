# blade-starter-sms

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-sms`（org.springblade:blade-starter-sms:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

簡訊、Spring Boot starter 封裝

- Java 檔：25 個
- 主要 package：`org.springblade.core.sms`、`org.springblade.core.sms.config`、`org.springblade.core.sms.constant`、`org.springblade.core.sms.enums`、`org.springblade.core.sms.model`、`org.springblade.core.sms.props`
- 內部依賴：`blade-core-auto`、`blade-core-tool`、`blade-starter-http`、`blade-starter-redis`

原碼在 `source/pgtalk-tool-service/blade-starter-sms/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


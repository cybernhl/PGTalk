# pgtalk-creditcard-starter

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-creditcard-starter`（org.springblade:pgtalk-creditcard-starter:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

信用卡、Spring Boot starter 封裝

- Java 檔：16 個
- 主要 package：`org.springblade.creditcard.config`、`org.springblade.creditcard.enums`、`org.springblade.creditcard.factory`、`org.springblade.creditcard.model`、`org.springblade.creditcard.props`、`org.springblade.creditcard.service`
- 內部依賴：`blade-biz-common`、`blade-starter-metrics`、`blade-starter-redis`、`blade-system-api`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-creditcard-starter/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


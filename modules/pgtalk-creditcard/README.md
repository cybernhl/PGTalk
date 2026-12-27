# pgtalk-creditcard

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-creditcard`（org.springblade:pgtalk-creditcard:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

信用卡

- Java 檔：23 個
- 主要 package：`org.springblade.creditcard`、`org.springblade.creditcard.adapter`、`org.springblade.creditcard.config`、`org.springblade.creditcard.controller`、`org.springblade.creditcard.feign`、`org.springblade.creditcard.service`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-creditcard-starter`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-finance-api`、`wdcx-im-movie-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-creditcard/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


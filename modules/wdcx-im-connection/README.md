# wdcx-im-connection

Shadow subproject 對應原 Maven module `pgtalk-im-service/wdcx-im-connection`（org.springblade:wdcx-im-connection:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

長連線接入、即時通訊

- Java 檔：58 個
- 主要 package：`org.springblade.im.connnection`、`org.springblade.im.connnection.common`、`org.springblade.im.connnection.conf`、`org.springblade.im.connnection.controller`、`org.springblade.im.connnection.event`、`org.springblade.im.connnection.listener`
- Spring Boot 入口：`ConnectApplication`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-redis`、`pgtalk-im-cache`、`wdcx-im-cache`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-im-service/wdcx-im-connection/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


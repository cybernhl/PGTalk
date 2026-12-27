# wdcx-im-dispatcher-starter

Shadow subproject 對應原 Maven module `pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-starter`（org.springblade:wdcx-im-dispatcher-starter:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息分發、Spring Boot starter 封裝、即時通訊

- Java 檔：15 個
- 主要 package：`org.springblade.im.push.common`、`org.springblade.im.push.conf`、`org.springblade.im.push.producer`、`org.springblade.im.push.service`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`pgtalk-im-cache`、`wdcx-im-cache`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-starter/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


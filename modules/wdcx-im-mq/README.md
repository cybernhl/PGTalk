# wdcx-im-mq

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-commom/wdcx-im-mq`（org.springblade:wdcx-im-mq:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息佇列（RabbitMQ）、即時通訊

- Java 檔：15 個
- 主要 package：`org.springblade.common.mq.constant`、`org.springblade.common.mq.consumer`、`org.springblade.common.mq.entity`、`org.springblade.common.mq.pool`、`org.springblade.common.mq.producer`、`org.springblade.common.mq.template`
- 內部依賴：無

原碼在 `source/pgtalk-app-service/pgtalk-commom/wdcx-im-mq/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


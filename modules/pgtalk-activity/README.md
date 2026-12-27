# pgtalk-activity

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-activity`（org.springblade:pgtalk-activity:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

活動

- Java 檔：152 個
- 主要 package：`org.springblade.activity`、`org.springblade.activity.cache`、`org.springblade.activity.config`、`org.springblade.activity.consumer`、`org.springblade.activity.consumer.concert`、`org.springblade.activity.consumer.popular`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-dict-api`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-mongo-model`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-friend-api`、`wdcx-im-group-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-activity/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


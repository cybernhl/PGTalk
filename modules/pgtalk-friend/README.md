# pgtalk-friend

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-friend`（org.springblade:pgtalk-friend:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

好友

- Java 檔：29 個
- 主要 package：`org.springblade.friend`、`org.springblade.friend.config`、`org.springblade.friend.controller`、`org.springblade.friend.feign`、`org.springblade.friend.model.vo`、`org.springblade.friend.sender`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-feed-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-friend/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


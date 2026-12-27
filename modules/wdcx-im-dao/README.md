# wdcx-im-dao

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/wdcx-im-dao`（org.springblade:wdcx-im-dao:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

即時通訊

- Java 檔：313 個
- 主要 package：`org.springblade.im.excel`、`org.springblade.im.excel.converters`、`org.springblade.im.mapper`
- 內部依賴：`blade-biz-common`、`blade-starter-excel`、`wdcx-im-activity-api`、`wdcx-im-coupon-api`、`wdcx-im-creaitcard-api`、`wdcx-im-feed-api`、`wdcx-im-finance-api`、`wdcx-im-friend-api`、`wdcx-im-group-api`、`wdcx-im-live-api`、`wdcx-im-movie-api`、`wdcx-im-operation-api`、`wdcx-im-third-api`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/wdcx-im-dao/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


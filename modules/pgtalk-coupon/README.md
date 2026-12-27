# pgtalk-coupon

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-coupon`（org.springblade:pgtalk-coupon:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：22 個
- 主要 package：`org.springblade.coupon`、`org.springblade.coupon.config`、`org.springblade.coupon.controller`、`org.springblade.coupon.enums`、`org.springblade.coupon.factory`、`org.springblade.coupon.feign`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-coupon/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


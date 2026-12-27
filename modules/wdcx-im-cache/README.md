# wdcx-im-cache

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-commom/wdcx-im-cache`（org.springblade:wdcx-im-cache:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

快取、即時通訊

- Java 檔：18 個
- 主要 package：`org.springblade.common.cache.announcement`、`org.springblade.common.cache.constant`、`org.springblade.common.cache.coupon`、`org.springblade.common.cache.email`、`org.springblade.common.cache.friend`、`org.springblade.common.cache.live`
- 內部依賴：`blade-core-boot`、`blade-starter-redis`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-commom/wdcx-im-cache/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


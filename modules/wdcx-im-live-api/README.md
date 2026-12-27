# wdcx-im-live-api

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-service-api/wdcx-im-live-api`（org.springblade:wdcx-im-live-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

對外 API 介面定義、即時通訊、直播

- Java 檔：176 個
- 主要 package：`org.springblade.im.live.constant`、`org.springblade.im.live.dto`、`org.springblade.im.live.entity`、`org.springblade.im.live.enums`、`org.springblade.im.live.feign`、`org.springblade.im.live.vo`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-starter-mybatis`、`blade-starter-tenant`

原碼在 `source/pgtalk-app-service/pgtalk-service-api/wdcx-im-live-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


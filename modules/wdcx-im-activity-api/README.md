# wdcx-im-activity-api

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-service-api/wdcx-im-activity-api`（org.springblade:wdcx-im-activity-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

對外 API 介面定義、活動、即時通訊

- Java 檔：152 個
- 主要 package：`org.springblade.im.activity.dto`、`org.springblade.im.activity.entity`、`org.springblade.im.activity.enums`、`org.springblade.im.activity.feign`、`org.springblade.im.activity.vo`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-starter-mybatis`、`blade-starter-tenant`

原碼在 `source/pgtalk-app-service/pgtalk-service-api/wdcx-im-activity-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


# pgtalk-mongo-model

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-mongo-model`（org.springblade:pgtalk-mongo-model:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

MongoDB

- Java 檔：9 個
- 主要 package：`org.springblade.mongo.model.document`、`org.springblade.mongo.model.utils`
- 內部依賴：`blade-biz-common`、`blade-starter-metrics`、`blade-starter-mongo`、`blade-starter-redis`、`blade-system-api`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-mongo-model/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


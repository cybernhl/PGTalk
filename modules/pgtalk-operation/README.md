# pgtalk-operation

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-operation`（org.springblade:pgtalk-operation:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

營運

- Java 檔：56 個
- 主要 package：`org.springblade.operation`、`org.springblade.operation.config`、`org.springblade.operation.controller`、`org.springblade.operation.feign`、`org.springblade.operation.model.dto`、`org.springblade.operation.model.vo`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-mongo-model`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-operation/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


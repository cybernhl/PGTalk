# blade-flow-api

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops-api/blade-flow-api`（org.springblade:blade-flow-api:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

對外 API 介面定義、流程（Flowable 工作流）

- Java 檔：8 個
- 主要 package：`org.springblade.flow.core.constant`、`org.springblade.flow.core.entity`、`org.springblade.flow.core.enums`、`org.springblade.flow.core.feign`、`org.springblade.flow.core.utils`
- 內部依賴：`blade-core-auto`、`blade-starter-mybatis`

原碼在 `source/pgtalk-admin-service/blade-ops-api/blade-flow-api/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


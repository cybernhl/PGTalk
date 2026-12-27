# blade-flow-design

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-flow-design`（org.springblade:blade-flow-design:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

流程（Flowable 工作流）

- Java 檔：8 個
- 主要 package：`org.springblade.flow`、`org.springblade.flow.config`、`org.springblade.flow.constant`、`org.springblade.flow.controller`、`org.springblade.flow.filter`
- Spring Boot 入口：`FlowDesignApplication`
- 內部依賴：`blade-core-launch`、`blade-starter-metrics`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-flow-design/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application-dev.yml`
- `src/main/resources/application-prod.yml`
- `src/main/resources/application-test.yml`
- `src/main/resources/application.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）


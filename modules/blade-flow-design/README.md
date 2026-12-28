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


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。

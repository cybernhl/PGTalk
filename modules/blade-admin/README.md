# blade-admin

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-admin`（org.springblade:blade-admin:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

管理後台

- Java 檔：8 個
- 主要 package：`org.springblade.admin`、`org.springblade.admin.config`、`org.springblade.admin.dingtalk`、`org.springblade.admin.security`
- 內部依賴：`blade-common`、`blade-core-launch`、`blade-starter-metrics`、`blade-starter-prometheus`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-admin/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/bootstrap.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）


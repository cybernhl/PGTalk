# blade-core-db

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-db`（org.springblade:blade-core-db:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

資料庫存取基礎、核心基礎

- Java 檔：2 個
- 主要 package：`org.springblade.core.db`、`org.springblade.core.db.config`
- 內部依賴：`blade-core-auto`、`blade-core-tool`

原碼在 `source/pgtalk-tool-service/blade-core-db/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/blade-db.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）


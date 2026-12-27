# blade-core-auto

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-auto`（org.springblade:blade-core-auto:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

annotation processor、核心基礎

- Java 檔：15 個
- 主要 package：`org.springblade.core.auto.annotation`、`org.springblade.core.auto.common`、`org.springblade.core.auto.factories`、`org.springblade.core.auto.service`
- 內部依賴：無

原碼在 `source/pgtalk-tool-service/blade-core-auto/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

